package ly.nidaa.app.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import ly.nidaa.app.MainActivity
import ly.nidaa.app.R
import ly.nidaa.app.data.preferences.UserSettings
import ly.nidaa.app.domain.engine.LibyaPrayerEngine
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object OngoingPrayerNotificationManager {

    private const val NOTIFICATION_ID = 4200

    fun update(context: Context, settings: UserSettings) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (!settings.ongoingCountdownEnabled) {
            manager.cancel(NOTIFICATION_ID)
            return
        }

        NidaaNotificationChannels.ensureAll(context)
        val now = ZonedDateTime.now(LibyaPrayerEngine.LIBYA_ZONE)
        val today = LibyaPrayerEngine.calculateDay(
            date = now.toLocalDate(),
            latitude = settings.effectiveLatitude,
            longitude = settings.effectiveLongitude,
            preset = settings.preset,
            offsets = settings.prayerOffsets
        )
        val tomorrow = LibyaPrayerEngine.calculateDay(
            date = now.toLocalDate().plusDays(1),
            latitude = settings.effectiveLatitude,
            longitude = settings.effectiveLongitude,
            preset = settings.preset,
            offsets = settings.prayerOffsets
        )
        val snapshot = LibyaPrayerEngine.computeNextPrayerState(now, today, tomorrow)
        val isNextFriday = snapshot.nextDateTime.toLocalDate().dayOfWeek == java.time.DayOfWeek.FRIDAY
        val prayerName = snapshot.nextPrayer.displayTitle(isNextFriday)
        val pattern = if (settings.use24HourFormat) "HH:mm" else "hh:mm a"
        val formattedTime = snapshot.nextDateTime.toLocalTime()
            .format(DateTimeFormatter.ofPattern(pattern, Locale.US))

        val openAppIntent = PendingIntent.getActivity(
            context,
            20,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, NidaaNotificationChannels.CHANNEL_ONGOING)
            .setSmallIcon(R.drawable.ic_stat_nidaa)
            .setContentTitle("$prayerName • $formattedTime")
            .setContentText("${settings.effectiveLocationName} — المتبقي حتى الأذان")
            .setWhen(snapshot.nextDateTime.toInstant().toEpochMilli())
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openAppIntent)
            .build()

        runCatching { manager.notify(NOTIFICATION_ID, notification) }
    }
}
