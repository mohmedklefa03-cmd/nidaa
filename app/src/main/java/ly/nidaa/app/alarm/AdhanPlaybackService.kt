package ly.nidaa.app.alarm

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import android.content.pm.ServiceInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ly.nidaa.app.MainActivity
import ly.nidaa.app.R
import ly.nidaa.app.domain.model.PrayerType

/**
 * Dedicated ForegroundService (FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK) that plays Adhan
 * or gentle chimes via AudioAttributes.USAGE_ALARM, supporting flip-to-mute (accelerometer)
 * and volume-button mute even when the screen is locked on Honor MagicOS.
 */
class AdhanPlaybackService : android.app.Service(), SensorEventListener {

    data class PlaybackState(
        val isPlaying: Boolean = false,
        val titleAr: String = "",
        val subtitleAr: String = "",
        val isTest: Boolean = false
    )

    companion object {
        const val ACTION_PLAY_ADHAN = "ly.nidaa.app.service.PLAY_ADHAN"
        const val ACTION_STOP_PLAYBACK = "ly.nidaa.app.service.STOP_PLAYBACK"

        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_SUBTITLE = "extra_subtitle"
        const val EXTRA_IS_FAJR = "extra_is_fajr"
        const val EXTRA_CUSTOM_URI = "extra_custom_uri"
        const val EXTRA_FLIP_TO_MUTE = "extra_flip_to_mute"
        const val EXTRA_IS_TEST = "extra_is_test"
        const val EXTRA_CHIME_RES = "extra_chime_res"

        private const val NOTIFICATION_ID = 4100
        private const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"

        private val _playbackState = MutableStateFlow(PlaybackState())
        val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

        fun createAdhanIntent(
            context: Context,
            titleAr: String,
            subtitleAr: String,
            isFajr: Boolean,
            customUri: String?,
            flipToMute: Boolean,
            isTest: Boolean = false
        ): Intent = Intent(context, AdhanPlaybackService::class.java).apply {
            action = ACTION_PLAY_ADHAN
            putExtra(EXTRA_TITLE, titleAr)
            putExtra(EXTRA_SUBTITLE, subtitleAr)
            putExtra(EXTRA_IS_FAJR, isFajr)
            putExtra(EXTRA_CUSTOM_URI, customUri)
            putExtra(EXTRA_FLIP_TO_MUTE, flipToMute)
            putExtra(EXTRA_IS_TEST, isTest)
        }

        fun createPreviewChimeIntent(
            context: Context,
            titleAr: String,
            subtitleAr: String,
            chimeRawRes: Int
        ): Intent = Intent(context, AdhanPlaybackService::class.java).apply {
            action = ACTION_PLAY_ADHAN
            putExtra(EXTRA_TITLE, titleAr)
            putExtra(EXTRA_SUBTITLE, subtitleAr)
            putExtra(EXTRA_CHIME_RES, chimeRawRes)
            putExtra(EXTRA_FLIP_TO_MUTE, false)
            putExtra(EXTRA_IS_TEST, true)
        }

        fun createStopIntent(context: Context): Intent =
            Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_STOP_PLAYBACK
            }

        fun isFajrPrayer(prayer: PrayerType?): Boolean =
            prayer == PrayerType.FAJR_1 || prayer == PrayerType.FAJR_2
    }

    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var audioManager: AudioManager? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var volumeReceiverRegistered = false
    private var playbackStartedAtMs = 0L
    private var sawNonFaceDown = false

    private val volumeButtonReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == VOLUME_CHANGED_ACTION) {
                val elapsed = System.currentTimeMillis() - playbackStartedAtMs
                if (elapsed > 500L && _playbackState.value.isPlaying) {
                    stopPlaybackAndSelf()
                }
            }
        }
    }

    override fun onBind(intent: Intent?): android.os.IBinder? = null

    override fun onCreate() {
        super.onCreate()
        NidaaNotificationChannels.ensureAll(this)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_PLAYBACK -> {
                stopPlaybackAndSelf()
                return START_NOT_STICKY
            }

            ACTION_PLAY_ADHAN, null -> {
                val title = intent?.getStringExtra(EXTRA_TITLE) ?: "حان الآن وقت الصلاة"
                val subtitle = intent?.getStringExtra(EXTRA_SUBTITLE) ?: "نداء"
                val isFajr = intent?.getBooleanExtra(EXTRA_IS_FAJR, false) ?: false
                val customUri = intent?.getStringExtra(EXTRA_CUSTOM_URI)
                val flipToMute = intent?.getBooleanExtra(EXTRA_FLIP_TO_MUTE, true) ?: true
                val isTest = intent?.getBooleanExtra(EXTRA_IS_TEST, false) ?: false
                val chimeRes = intent?.getIntExtra(EXTRA_CHIME_RES, 0) ?: 0

                startForegroundPlaybackNotification(title, subtitle)
                beginPlayback(
                    titleAr = title,
                    subtitleAr = subtitle,
                    isFajr = isFajr,
                    customUri = customUri,
                    flipToMute = flipToMute,
                    isTest = isTest,
                    chimeRes = chimeRes
                )
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundPlaybackNotification(title: String, subtitle: String) {
        val openAppIntent = PendingIntent.getActivity(
            this,
            10,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val muteIntent = PendingIntent.getService(
            this,
            11,
            createStopIntent(this),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification: Notification = NotificationCompat.Builder(this, NidaaNotificationChannels.CHANNEL_ADHAN_PLAYBACK)
            .setSmallIcon(R.drawable.ic_stat_nidaa)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(openAppIntent)
            .addAction(0, getString(R.string.action_mute_adhan), muteIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun beginPlayback(
        titleAr: String,
        subtitleAr: String,
        isFajr: Boolean,
        customUri: String?,
        flipToMute: Boolean,
        isTest: Boolean,
        chimeRes: Int
    ) {
        releaseMediaAndSensors()

        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Nidaa:AdhanPlayback")?.apply {
            setReferenceCounted(false)
            acquire(6 * 60 * 1000L)
        }

        requestAlarmAudioFocus()

        val alarmAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val fallbackRawRes = when {
            chimeRes != 0 -> chimeRes
            isFajr -> R.raw.adhan_fajr
            else -> R.raw.adhan_standard
        }

        val player = createPreparedPlayer(
            customUri = if (chimeRes != 0) null else customUri,
            fallbackRawRes = fallbackRawRes,
            attrs = alarmAttrs
        )

        if (player == null) {
            stopPlaybackAndSelf()
            return
        }

        mediaPlayer = player
        playbackStartedAtMs = System.currentTimeMillis()
        sawNonFaceDown = false
        _playbackState.value = PlaybackState(
            isPlaying = true,
            titleAr = titleAr,
            subtitleAr = subtitleAr,
            isTest = isTest
        )

        if (flipToMute) {
            accelerometer?.let {
                sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            }
        }
        registerVolumeMuteReceiver()

        player.setOnCompletionListener {
            stopPlaybackAndSelf()
        }
        player.setOnErrorListener { _, _, _ ->
            stopPlaybackAndSelf()
            true
        }
        runCatching { player.start() }.onFailure { stopPlaybackAndSelf() }
    }

    private fun createPreparedPlayer(
        customUri: String?,
        fallbackRawRes: Int,
        attrs: AudioAttributes
    ): MediaPlayer? {
        if (!customUri.isNullOrBlank()) {
            val customPlayer = runCatching {
                MediaPlayer().apply {
                    setAudioAttributes(attrs)
                    setDataSource(this@AdhanPlaybackService, Uri.parse(customUri))
                    prepare()
                }
            }.getOrNull()
            if (customPlayer != null) return customPlayer
        }

        return runCatching {
            val afd = resources.openRawResourceFd(fallbackRawRes)
            MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                prepare()
            }
        }.getOrNull()
    }

    private fun requestAlarmAudioFocus() {
        val am = audioManager ?: return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attrs)
            .setAcceptsDelayedFocusGain(false)
            .setOnAudioFocusChangeListener { /* keep playing alarm unless user mutes */ }
            .build()
        audioFocusRequest = req
        runCatching { am.requestAudioFocus(req) }
    }

    private fun registerVolumeMuteReceiver() {
        if (volumeReceiverRegistered) return
        val filter = IntentFilter(VOLUME_CHANGED_ACTION)
        runCatching {
            ContextCompat.registerReceiver(
                this,
                volumeButtonReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
            volumeReceiverRegistered = true
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return
        val z = event.values[2]
        val elapsed = System.currentTimeMillis() - playbackStartedAtMs
        if (z > -4.0f) {
            sawNonFaceDown = true
        }
        // Only mute when the phone was upright/face-up and then turned face-down after grace period
        if (sawNonFaceDown && elapsed > 1200L && z < -7.5f) {
            stopPlaybackAndSelf()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun stopPlaybackAndSelf() {
        releaseMediaAndSensors()
        _playbackState.value = PlaybackState(isPlaying = false)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releaseMediaAndSensors() {
        runCatching { sensorManager?.unregisterListener(this) }
        if (volumeReceiverRegistered) {
            runCatching { unregisterReceiver(volumeButtonReceiver) }
            volumeReceiverRegistered = false
        }
        mediaPlayer?.let { p ->
            runCatching { if (p.isPlaying) p.stop() }
            runCatching { p.reset() }
            runCatching { p.release() }
        }
        mediaPlayer = null

        audioFocusRequest?.let { req ->
            runCatching { audioManager?.abandonAudioFocusRequest(req) }
        }
        audioFocusRequest = null

        wakeLock?.let { wl ->
            runCatching { if (wl.isHeld) wl.release() }
        }
        wakeLock = null
    }

    override fun onDestroy() {
        releaseMediaAndSensors()
        _playbackState.value = PlaybackState(isPlaying = false)
        super.onDestroy()
    }
}
