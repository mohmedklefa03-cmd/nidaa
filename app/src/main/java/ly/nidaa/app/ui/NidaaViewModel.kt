package ly.nidaa.app.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ly.nidaa.app.R
import ly.nidaa.app.alarm.AdhanPlaybackService
import ly.nidaa.app.alarm.PrayerAlarmScheduler
import ly.nidaa.app.alarm.ReadinessChecker
import ly.nidaa.app.alarm.ReadinessState
import ly.nidaa.app.data.local.AdhkarProgressEntity
import ly.nidaa.app.data.local.AlarmAuditLogEntity
import ly.nidaa.app.data.local.NidaaDatabase
import ly.nidaa.app.data.location.OfflineGpsLocator
import ly.nidaa.app.data.location.OfflineGpsResult
import ly.nidaa.app.data.preferences.NidaaPreferencesRepository
import ly.nidaa.app.data.preferences.UserSettings
import ly.nidaa.app.data.preferences.WorshipAlertKey
import ly.nidaa.app.domain.data.AdhkarCatalog
import ly.nidaa.app.domain.data.AdhkarCategory
import ly.nidaa.app.domain.engine.HijriCalendarEngine
import ly.nidaa.app.domain.engine.LibyaPrayerEngine
import ly.nidaa.app.domain.engine.QiblaCalculator
import ly.nidaa.app.domain.engine.WorshipContextEngine
import ly.nidaa.app.domain.engine.WorshipNowAction
import ly.nidaa.app.domain.model.CalculationPreset
import ly.nidaa.app.domain.model.DayPrayerTimes
import ly.nidaa.app.domain.model.NextPrayerSnapshot
import ly.nidaa.app.domain.model.PrayerType
import ly.nidaa.app.domain.model.ThemeMode
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class NidaaUiState(
    val settings: UserSettings = UserSettings(),
    val now: ZonedDateTime = ZonedDateTime.now(LibyaPrayerEngine.LIBYA_ZONE),
    val todayTimes: DayPrayerTimes? = null,
    val tomorrowTimes: DayPrayerTimes? = null,
    val nextSnapshot: NextPrayerSnapshot? = null,
    val worshipAction: WorshipNowAction? = null,
    val hijriInfo: HijriCalendarEngine.HijriDateInfo? = null,
    val qiblaBearingDeg: Double = 121.1,
    val qiblaDistanceKm: Double = 0.0,
    val adhkarProgress: Map<String, Int> = emptyMap(),
    val auditLogs: List<AlarmAuditLogEntity> = emptyList(),
    val readiness: ReadinessState = ReadinessState(
        notificationsGranted = false,
        exactAlarmsGranted = false,
        batteryOptimizationIgnored = false,
        isHonorOrHuawei = false,
        deviceLabel = ""
    ),
    val playbackState: AdhanPlaybackService.PlaybackState = AdhanPlaybackService.PlaybackState(),
    val gpsStatusMessage: String? = null,
    val isDetectingGps: Boolean = false,
    val testCountdownSeconds: Int = 0
)

class NidaaViewModel(application: Application) : AndroidViewModel(application) {

    private val appCtx = application.applicationContext
    private val prefs = NidaaPreferencesRepository(appCtx)
    private val db = NidaaDatabase.getInstance(appCtx)
    private val gpsLocator = OfflineGpsLocator(appCtx)

    private val readinessFlow = MutableStateFlow(ReadinessChecker.check(appCtx))
    private val gpsMessageFlow = MutableStateFlow<String?>(null)
    private val isDetectingGpsFlow = MutableStateFlow(false)
    private val testTargetMillisFlow = MutableStateFlow(0L)

    private val secondTicker = flow {
        while (true) {
            emit(ZonedDateTime.now(LibyaPrayerEngine.LIBYA_ZONE))
            delay(1_000L)
        }
    }

    private val todayKeyFlow = flow {
        var lastKey = ""
        while (true) {
            val today = LocalDate.now(LibyaPrayerEngine.LIBYA_ZONE)
            val key = today.toString()
            if (key != lastKey) {
                lastKey = key
                emit(key)
            }
            delay(30_000L)
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val adhkarProgressFlow = todayKeyFlow.flatMapLatest { dateKey ->
        db.adhkarProgressDao().observeForDate(dateKey)
    }

    val uiState: StateFlow<NidaaUiState> = combine(
        prefs.settingsFlow,
        secondTicker,
        adhkarProgressFlow,
        db.alarmAuditLogDao().observeLatest(),
        combine(readinessFlow, gpsMessageFlow, isDetectingGpsFlow, testTargetMillisFlow, AdhanPlaybackService.playbackState) { r, msg, gpsBusy, testTarget, pb ->
            TransientState(r, msg, gpsBusy, testTarget, pb)
        }
    ) { settings, now, adhkarEntities, logs, transient ->
        val date = now.toLocalDate()
        val todayTimes = LibyaPrayerEngine.calculateDay(
            date = date,
            latitude = settings.effectiveLatitude,
            longitude = settings.effectiveLongitude,
            preset = settings.preset,
            offsets = settings.prayerOffsets
        )
        val tomorrowTimes = LibyaPrayerEngine.calculateDay(
            date = date.plusDays(1),
            latitude = settings.effectiveLatitude,
            longitude = settings.effectiveLongitude,
            preset = settings.preset,
            offsets = settings.prayerOffsets
        )
        val snapshot = LibyaPrayerEngine.computeNextPrayerState(now, todayTimes, tomorrowTimes)
        val worship = WorshipContextEngine.computeCurrentAction(now, todayTimes, settings.hijriDayOffset)
        val hijri = HijriCalendarEngine.toHijri(date, settings.hijriDayOffset)
        val qibla = QiblaCalculator.calculate(settings.effectiveLatitude, settings.effectiveLongitude)

        val remainingTestSec = if (transient.testTargetMillis > 0L) {
            val diffMs = transient.testTargetMillis - System.currentTimeMillis()
            if (diffMs > 0L) ((diffMs + 999L) / 1000L).toInt() else 0
        } else 0

        NidaaUiState(
            settings = settings,
            now = now,
            todayTimes = todayTimes,
            tomorrowTimes = tomorrowTimes,
            nextSnapshot = snapshot,
            worshipAction = worship,
            hijriInfo = hijri,
            qiblaBearingDeg = qibla.bearingDegrees,
            qiblaDistanceKm = qibla.distanceKm,
            adhkarProgress = adhkarEntities.associate { it.dhikrId to it.currentCount },
            auditLogs = logs,
            readiness = transient.readiness,
            playbackState = transient.playbackState,
            gpsStatusMessage = transient.gpsMessage,
            isDetectingGps = transient.isDetectingGps,
            testCountdownSeconds = remainingTestSec
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = NidaaUiState(readiness = ReadinessChecker.check(appCtx))
    )

    private data class TransientState(
        val readiness: ReadinessState,
        val gpsMessage: String?,
        val isDetectingGps: Boolean,
        val testTargetMillis: Long,
        val playbackState: AdhanPlaybackService.PlaybackState
    )

    init {
        viewModelScope.launch {
            val cutoff = LocalDate.now(LibyaPrayerEngine.LIBYA_ZONE).minusDays(7).toString()
            runCatching { db.adhkarProgressDao().pruneOlderThan(cutoff) }
        }
    }

    fun refreshReadiness() {
        readinessFlow.value = ReadinessChecker.check(appCtx)
    }

    fun selectCity(cityId: String) {
        viewModelScope.launch {
            prefs.selectCity(cityId)
            gpsMessageFlow.value = null
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun detectOfflineGpsLocation() {
        if (isDetectingGpsFlow.value) return
        viewModelScope.launch {
            isDetectingGpsFlow.value = true
            gpsMessageFlow.value = "جاري التقاط إحداثيات GPS دون إنترنت..."
            when (val res = gpsLocator.detectCurrentLocation()) {
                is OfflineGpsResult.Success -> {
                    val distRounded = res.distanceKm.toInt()
                    val label = if (distRounded <= 8) {
                        res.nearestCityNameAr
                    } else {
                        "بالقرب من ${res.nearestCityNameAr}"
                    }
                    prefs.setExactGpsLocation(
                        nearestCityId = res.nearestCityId,
                        latitude = res.latitude,
                        longitude = res.longitude,
                        label = label
                    )
                    gpsMessageFlow.value = "تم التحديد: $label (${String.format(Locale.US, "%.3f°N, %.3f°E", res.latitude, res.longitude)})"
                    PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
                }
                is OfflineGpsResult.Failure -> {
                    gpsMessageFlow.value = res.reasonAr
                }
            }
            isDetectingGpsFlow.value = false
        }
    }

    fun clearGpsMessage() {
        gpsMessageFlow.value = null
    }

    fun cyclePrayerAlertMode(prayer: PrayerType) {
        if (!prayer.hasAdhan) return
        viewModelScope.launch {
            val current = prefs.currentSettings().alertModeFor(prayer)
            prefs.setPrayerAlertMode(prayer, current.next())
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun setPreset(preset: CalculationPreset) {
        viewModelScope.launch {
            prefs.setPreset(preset)
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun adjustPrayerOffset(prayer: PrayerType, delta: Int) {
        viewModelScope.launch {
            val current = prefs.currentSettings().prayerOffsets.forPrayer(prayer)
            prefs.setPrayerOffset(prayer, current + delta)
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun resetAllOffsets() {
        viewModelScope.launch {
            prefs.resetAllOffsets()
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun adjustIqamaOffset(prayer: PrayerType, delta: Int) {
        viewModelScope.launch {
            val current = prefs.currentSettings().iqamaOffsets.forPrayer(prayer) ?: return@launch
            prefs.setIqamaOffset(prayer, current + delta)
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun setPreAdhanMinutes(minutes: Int) {
        viewModelScope.launch {
            prefs.setPreAdhanMinutes(minutes)
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun setIqamaAlertEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setIqamaAlertEnabled(enabled)
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun setFlipToMute(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setFlipToMute(enabled)
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun setOngoingCountdown(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setOngoingCountdown(enabled)
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun setHijriDayOffset(offset: Int) {
        viewModelScope.launch {
            prefs.setHijriDayOffset(offset)
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun setUse24HourFormat(use24h: Boolean) {
        viewModelScope.launch {
            prefs.setUse24HourFormat(use24h)
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefs.setThemeMode(mode)
        }
    }

    fun setWorshipAlert(key: WorshipAlertKey, enabled: Boolean) {
        viewModelScope.launch {
            prefs.setWorshipAlert(key, enabled)
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun saveCustomAdhanUri(uri: Uri, isFajr: Boolean) {
        runCatching {
            appCtx.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val displayName = resolveDisplayName(uri)
        viewModelScope.launch {
            if (isFajr) {
                prefs.setCustomFajrAdhan(uri.toString(), displayName)
            } else {
                prefs.setCustomStandardAdhan(uri.toString(), displayName)
            }
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun resetCustomAdhan(isFajr: Boolean) {
        viewModelScope.launch {
            if (isFajr) {
                prefs.setCustomFajrAdhan(null, null)
            } else {
                prefs.setCustomStandardAdhan(null, null)
            }
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun previewAdhan(isFajr: Boolean) {
        val s = uiState.value.settings
        val svc = AdhanPlaybackService.createAdhanIntent(
            context = appCtx,
            titleAr = if (isFajr) "معاينة أذان الفجر" else "معاينة الأذان الأساسي",
            subtitleAr = if (isFajr) (s.customFajrAdhanName ?: "الأذان المدمج للفجر") else (s.customStandardAdhanName ?: "الأذان المدمج"),
            isFajr = isFajr,
            customUri = if (isFajr) s.customFajrAdhanUri else s.customStandardAdhanUri,
            flipToMute = s.flipToMuteEnabled,
            isTest = true
        )
        runCatching { ContextCompat.startForegroundService(appCtx, svc) }
    }

    fun previewPreAdhanChime() {
        val svc = AdhanPlaybackService.createPreviewChimeIntent(
            context = appCtx,
            titleAr = "معاينة نغمة ما قبل الأذان",
            subtitleAr = "تنبيه هادئ قبل دخول الوقت",
            chimeRawRes = R.raw.chime_pre_adhan
        )
        runCatching { ContextCompat.startForegroundService(appCtx, svc) }
    }

    fun stopAdhanPlayback() {
        runCatching { appCtx.startService(AdhanPlaybackService.createStopIntent(appCtx)) }
    }

    fun triggerTenSecondAlarmTest() {
        viewModelScope.launch {
            val triggerAt = PrayerAlarmScheduler.scheduleTenSecondTest(appCtx)
            testTargetMillisFlow.value = triggerAt
        }
    }

    fun rescheduleAlarmsNow() {
        viewModelScope.launch {
            PrayerAlarmScheduler.rescheduleAllFromStorage(appCtx)
        }
    }

    fun incrementDhikr(dhikrId: String, targetCount: Int) {
        val current = uiState.value.adhkarProgress[dhikrId] ?: 0
        if (current >= targetCount) return
        val next = current + 1
        val dateKey = LocalDate.now(LibyaPrayerEngine.LIBYA_ZONE).toString()
        viewModelScope.launch {
            db.adhkarProgressDao().upsert(
                AdhkarProgressEntity(
                    dateKey = dateKey,
                    dhikrId = dhikrId,
                    currentCount = next,
                    completed = next >= targetCount
                )
            )
        }
    }

    fun resetDhikr(dhikrId: String) {
        val dateKey = LocalDate.now(LibyaPrayerEngine.LIBYA_ZONE).toString()
        viewModelScope.launch {
            db.adhkarProgressDao().resetOne(dateKey, dhikrId)
        }
    }

    fun resetCategoryAdhkar(category: AdhkarCategory) {
        val dateKey = LocalDate.now(LibyaPrayerEngine.LIBYA_ZONE).toString()
        val ids = AdhkarCatalog.byCategory(category).map { it.id }
        viewModelScope.launch {
            db.adhkarProgressDao().resetCategory(dateKey, ids)
        }
    }

    private fun resolveDisplayName(uri: Uri): String {
        return runCatching {
            appCtx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull() ?: "ملف صوتي مخصص"
    }
}

fun formatTime(time: java.time.LocalTime, use24h: Boolean): String {
    val pattern = if (use24h) "HH:mm" else "hh:mm"
    val base = time.format(DateTimeFormatter.ofPattern(pattern, Locale.US))
    if (use24h) return base
    val suffix = if (time.hour < 12) "ص" else "م"
    return "$base $suffix"
}

fun formatDurationHms(duration: java.time.Duration): String {
    val total = duration.seconds.coerceAtLeast(0L)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

fun formatDurationArabicCompact(duration: java.time.Duration): String {
    val totalMin = (duration.seconds.coerceAtLeast(0L) + 59L) / 60L
    val h = totalMin / 60
    val m = totalMin % 60
    return when {
        h > 0 && m > 0 -> "${h}س ${m}د"
        h > 0 -> "${h} ساعة"
        else -> "${m} دقيقة"
    }
}
