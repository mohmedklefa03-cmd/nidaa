package ly.nidaa.app.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ly.nidaa.app.MainActivity
import ly.nidaa.app.R
import ly.nidaa.app.data.local.AlarmAuditLogEntity
import ly.nidaa.app.data.local.NidaaDatabase
import ly.nidaa.app.domain.model.PrayerAlertMode

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        NidaaNotificationChannels.ensureAll(context)

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Nidaa:AlarmReceiver")?.apply {
            setReferenceCounted(false)
            acquire(20_000L)
        }

        val title = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_TITLE) ?: "حان الآن وقت الصلاة"
        val subtitle = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_SUBTITLE) ?: "نداء"
        val alertMode = PrayerAlertMode.fromId(intent.getStringExtra(PrayerAlarmScheduler.EXTRA_ALERT_MODE))
        val isFajr = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_FAJR, false)
        val customUri = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CUSTOM_URI)
        val flipToMute = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_FLIP_TO_MUTE, true)

        when (action) {
            PrayerAlarmScheduler.ACTION_MUTE_ADHAN -> {
                context.startService(AdhanPlaybackService.createStopIntent(context))
            }

            PrayerAlarmScheduler.ACTION_TEST_ADHAN -> {
                val svc = AdhanPlaybackService.createAdhanIntent(
                    context = context,
                    titleAr = title,
                    subtitleAr = subtitle,
                    isFajr = false,
                    customUri = customUri,
                    flipToMute = flipToMute,
                    isTest = true
                )
                runCatching { ContextCompat.startForegroundService(context, svc) }
            }

            PrayerAlarmScheduler.ACTION_PRAYER_ADHAN -> {
                when (alertMode) {
                    PrayerAlertMode.ADHAN -> {
                        val svc = AdhanPlaybackService.createAdhanIntent(
                            context = context,
                            titleAr = title,
                            subtitleAr = subtitle,
                            isFajr = isFajr,
                            customUri = customUri,
                            flipToMute = flipToMute,
                            isTest = false
                        )
                        runCatching { ContextCompat.startForegroundService(context, svc) }
                    }
                    PrayerAlertMode.SILENT_NOTIFICATION -> {
                        postStandardNotification(
                            context = context,
                            channelId = NidaaNotificationChannels.CHANNEL_PRE_ADHAN,
                            notifId = 5100 + (((intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_ID)?.hashCode() ?: 0) and 0x7FFFFFFF) % 50),
                            title = title,
                            subtitle = subtitle
                        )
                    }
                    PrayerAlertMode.OFF -> Unit
                }
            }

            PrayerAlarmScheduler.ACTION_PRE_ADHAN -> {
                postStandardNotification(
                    context = context,
                    channelId = NidaaNotificationChannels.CHANNEL_PRE_ADHAN,
                    notifId = 5200,
                    title = title,
                    subtitle = subtitle
                )
            }

            PrayerAlarmScheduler.ACTION_IQAMA -> {
                postStandardNotification(
                    context = context,
                    channelId = NidaaNotificationChannels.CHANNEL_IQAMA,
                    notifId = 5300,
                    title = title,
                    subtitle = subtitle
                )
            }

            PrayerAlarmScheduler.ACTION_WORSHIP_ALERT -> {
                postStandardNotification(
                    context = context,
                    channelId = NidaaNotificationChannels.CHANNEL_WORSHIP,
                    notifId = 5400 + ((title.hashCode() and 0x7FFFFFFF) % 100),
                    title = title,
                    subtitle = subtitle
                )
            }
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = NidaaDatabase.getInstance(context.applicationContext)
                db.alarmAuditLogDao().insert(
                    AlarmAuditLogEntity(
                        timestampMillis = System.currentTimeMillis(),
                        eventType = if (action == PrayerAlarmScheduler.ACTION_TEST_ADHAN) "TEST_FIRED" else "ALARM_FIRED",
                        label = title,
                        triggerAtMillis = System.currentTimeMillis(),
                        status = "DELIVERED"
                    )
                )
                db.alarmAuditLogDao().trimToLatest30()

                if (action != PrayerAlarmScheduler.ACTION_MUTE_ADHAN &&
                    action != PrayerAlarmScheduler.ACTION_TEST_ADHAN
                ) {
                    PrayerAlarmScheduler.rescheduleAllFromStorage(context.applicationContext)
                }
            } finally {
                wakeLock?.let { if (it.isHeld) runCatching { it.release() } }
                pendingResult.finish()
            }
        }
    }

    private fun postStandardNotification(
        context: Context,
        channelId: String,
        notifId: Int,
        title: String,
        subtitle: String
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val openApp = PendingIntent.getActivity(
            context,
            notifId,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val n = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_nidaa)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openApp)
            .build()

        runCatching { manager.notify(notifId, n) }
    }
}
