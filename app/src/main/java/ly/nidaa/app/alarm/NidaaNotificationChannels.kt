package ly.nidaa.app.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import ly.nidaa.app.R

object NidaaNotificationChannels {

    const val CHANNEL_ADHAN_PLAYBACK = "nidaa_adhan_playback"
    const val CHANNEL_PRE_ADHAN = "nidaa_pre_adhan"
    const val CHANNEL_IQAMA = "nidaa_iqama"
    const val CHANNEL_WORSHIP = "nidaa_worship"
    const val CHANNEL_ONGOING = "nidaa_ongoing_countdown"

    fun ensureAll(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val alarmAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val notifAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val preAdhanUri = Uri.parse("android.resource://${context.packageName}/${R.raw.chime_pre_adhan}")
        val iqamaUri = Uri.parse("android.resource://${context.packageName}/${R.raw.chime_iqama}")
        val worshipUri = Uri.parse("android.resource://${context.packageName}/${R.raw.chime_worship}")

        val channels = listOf(
            // Adhan audio is played directly by AdhanPlaybackService via USAGE_ALARM so channel stays silent (zero double audio)
            NotificationChannel(
                CHANNEL_ADHAN_PLAYBACK,
                context.getString(R.string.channel_adhan_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_adhan_desc)
                setSound(null, null)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_PRE_ADHAN,
                context.getString(R.string.channel_pre_adhan_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.channel_pre_adhan_desc)
                setSound(preAdhanUri, notifAttrs)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_IQAMA,
                context.getString(R.string.channel_iqama_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_iqama_desc)
                setSound(iqamaUri, alarmAttrs)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_WORSHIP,
                context.getString(R.string.channel_worship_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.channel_worship_desc)
                setSound(worshipUri, notifAttrs)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_ONGOING,
                context.getString(R.string.channel_ongoing_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.channel_ongoing_desc)
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
        )

        manager.createNotificationChannels(channels)
    }
}
