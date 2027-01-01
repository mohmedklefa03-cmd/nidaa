package ly.nidaa.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ly.nidaa.app.MainActivity
import ly.nidaa.app.data.local.AlarmAuditLogEntity
import ly.nidaa.app.data.local.NidaaDatabase
import ly.nidaa.app.data.preferences.NidaaPreferencesRepository
import ly.nidaa.app.data.preferences.UserSettings
import ly.nidaa.app.domain.engine.HijriCalendarEngine
import ly.nidaa.app.domain.engine.LibyaPrayerEngine
import ly.nidaa.app.domain.model.DayPrayerTimes
import ly.nidaa.app.domain.model.PrayerAlertMode
import ly.nidaa.app.domain.model.PrayerType
import ly.nidaa.app.widget.NidaaGlanceWidget
import java.time.DayOfWeek
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Bulletproof AlarmManager.setAlarmClock() scheduler built to wake Honor MagicOS,
 * Huawei EMUI, and Xiaomi MIUI reliably out of Deep Doze.
 */
object PrayerAlarmScheduler {

    const val ACTION_PRAYER_ADHAN = "ly.nidaa.app.ACTION_PRAYER_ADHAN"
    const val ACTION_PRE_ADHAN = "ly.nidaa.app.ACTION_PRE_ADHAN"
    const val ACTION_IQAMA = "ly.nidaa.app.ACTION_IQAMA"
    const val ACTION_WORSHIP_ALERT = "ly.nidaa.app.ACTION_WORSHIP_ALERT"
    const val ACTION_TEST_ADHAN = "ly.nidaa.app.ACTION_TEST_ADHAN"
    const val ACTION_MUTE_ADHAN = "ly.nidaa.app.ACTION_MUTE_ADHAN"

    const val EXTRA_PRAYER_ID = "extra_prayer_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_SUBTITLE = "extra_subtitle"
    const val EXTRA_ALERT_MODE = "extra_alert_mode"
    const val EXTRA_IS_FAJR = "extra_is_fajr"
    const val EXTRA_CUSTOM_URI = "extra_custom_uri"
    const val EXTRA_FLIP_TO_MUTE = "extra_flip_to_mute"
    const val EXTRA_TIME_LABEL = "extra_time_label"

    private const val TEST_REQUEST_CODE = 9999
    private val KNOWN_REQUEST_CODES = (1000..1120).toList()

    private data class PlannedAlarm(
        val requestCode: Int,
        val action: String,
        val triggerAtMillis: Long,
        val prayerId: String? = null,
        val titleAr: String,
        val subtitleAr: String,
        val alertMode: String = PrayerAlertMode.ADHAN.id,
        val isFajr: Boolean = false,
        val customUri: String? = null,
        val flipToMute: Boolean = true,
        val timeLabel: String = ""
    )

    suspend fun rescheduleAllFromStorage(context: Context): Int = withContext(Dispatchers.IO) {
        val prefs = NidaaPreferencesRepository(context)
        val settings = prefs.currentSettings()
        rescheduleAll(context, settings)
    }

    suspend fun rescheduleAll(context: Context, settings: UserSettings): Int = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        NidaaNotificationChannels.ensureAll(appCtx)
        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return@withContext 0

        cancelAllManagedAlarms(appCtx, alarmManager)

        val now = ZonedDateTime.now(LibyaPrayerEngine.LIBYA_ZONE)
        val nowMillis = now.toInstant().toEpochMilli()
        val planned = mutableListOf<PlannedAlarm>()

        var reqCode = 1000
        for (dayOffset in 0L..1L) {
            val date = now.toLocalDate().plusDays(dayOffset)
            val dayTimes = LibyaPrayerEngine.calculateDay(
                date = date,
                latitude = settings.effectiveLatitude,
                longitude = settings.effectiveLongitude,
                preset = settings.preset,
                offsets = settings.prayerOffsets
            )
            reqCode = collectPrayerAlarms(settings, dayTimes, nowMillis, planned, reqCode)
            reqCode = collectWorshipAlarms(settings, dayTimes, nowMillis, planned, reqCode)
        }

        val canUseAlarmClock = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        var scheduledCount = 0
        for (item in planned.sortedBy { it.triggerAtMillis }) {
            val success = scheduleSingleAlarmClock(appCtx, alarmManager, item, canUseAlarmClock)
            if (success) scheduledCount++
        }

        val db = NidaaDatabase.getInstance(appCtx)
        val nextAlarm = planned.minByOrNull { it.triggerAtMillis }
        if (nextAlarm != null) {
            db.alarmAuditLogDao().insert(
                AlarmAuditLogEntity(
                    timestampMillis = System.currentTimeMillis(),
                    eventType = if (canUseAlarmClock) "ALARM_CLOCK_SET" else "FALLBACK_IDLE_SET",
                    label = "${nextAlarm.titleAr} (${settings.effectiveLocationName}) • إجمالي $scheduledCount",
                    triggerAtMillis = nextAlarm.triggerAtMillis,
                    status = if (canUseAlarmClock) "OK" else "EXACT_DENIED"
                )
            )
            db.alarmAuditLogDao().trimToLatest30()
        }

        OngoingPrayerNotificationManager.update(appCtx, settings)
        runCatching { NidaaGlanceWidget.updateAllWidgets(appCtx) }

        scheduledCount
    }

    private fun collectPrayerAlarms(
        settings: UserSettings,
        day: DayPrayerTimes,
        nowMillis: Long,
        out: MutableList<PlannedAlarm>,
        startCode: Int
    ): Int {
        var code = startCode
        val fmt = DateTimeFormatter.ofPattern(if (settings.use24HourFormat) "HH:mm" else "hh:mm a", Locale.US)

        for (prayer in PrayerType.ADHAN_PRAYERS) {
            val alertMode = settings.alertModeFor(prayer)
            if (alertMode == PrayerAlertMode.OFF) continue

            val prayerTime = day.timeFor(prayer)
            val prayerDt = day.date.atTime(prayerTime).atZone(LibyaPrayerEngine.LIBYA_ZONE)
            val prayerMillis = prayerDt.toInstant().toEpochMilli()
            val timeStr = prayerTime.format(fmt)
            val title = prayer.displayTitle(day.isFriday)
            val isFajr = prayer == PrayerType.FAJR_1 || prayer == PrayerType.FAJR_2

            if (prayerMillis > nowMillis + 2_000L) {
                out += PlannedAlarm(
                    requestCode = code++,
                    action = ACTION_PRAYER_ADHAN,
                    triggerAtMillis = prayerMillis,
                    prayerId = prayer.id,
                    titleAr = if (prayer == PrayerType.FAJR_1) "الأذان الأول للفجر" else "حان الآن وقت $title",
                    subtitleAr = "${settings.effectiveLocationName} • $timeStr",
                    alertMode = alertMode.id,
                    isFajr = isFajr,
                    customUri = if (isFajr) settings.customFajrAdhanUri else settings.customStandardAdhanUri,
                    flipToMute = settings.flipToMuteEnabled,
                    timeLabel = timeStr
                )
            }

            // Pre-Adhan gentle chime (for 5 daily obligatory prayers only)
            if (prayer.isObligatory && settings.preAdhanMinutes > 0) {
                val preMillis = prayerMillis - (settings.preAdhanMinutes * 60_000L)
                if (preMillis > nowMillis + 2_000L) {
                    out += PlannedAlarm(
                        requestCode = code++,
                        action = ACTION_PRE_ADHAN,
                        triggerAtMillis = preMillis,
                        prayerId = prayer.id,
                        titleAr = "اقترب وقت $title",
                        subtitleAr = "متبقي ${settings.preAdhanMinutes} دقيقة • ${settings.effectiveLocationName}",
                        alertMode = PrayerAlertMode.SILENT_NOTIFICATION.id,
                        timeLabel = timeStr
                    )
                }
            }

            // Iqama alert (for 5 daily obligatory prayers)
            if (prayer.hasIqama && settings.iqamaAlertEnabled) {
                val iqamaTime = day.iqamaTimeFor(prayer, settings.iqamaOffsets)
                if (iqamaTime != null) {
                    val iqamaDt = day.date.atTime(iqamaTime).atZone(LibyaPrayerEngine.LIBYA_ZONE)
                    val iqamaMillis = iqamaDt.toInstant().toEpochMilli()
                    if (iqamaMillis > nowMillis + 2_000L) {
                        out += PlannedAlarm(
                            requestCode = code++,
                            action = ACTION_IQAMA,
                            triggerAtMillis = iqamaMillis,
                            prayerId = prayer.id,
                            titleAr = "إقامة صلاة $title",
                            subtitleAr = "حيّ على الفلاح • ${settings.effectiveLocationName}",
                            alertMode = PrayerAlertMode.SILENT_NOTIFICATION.id,
                            timeLabel = iqamaTime.format(fmt)
                        )
                    }
                }
            }
        }
        return code
    }

    private fun collectWorshipAlarms(
        settings: UserSettings,
        day: DayPrayerTimes,
        nowMillis: Long,
        out: MutableList<PlannedAlarm>,
        startCode: Int
    ): Int {
        var code = startCode
        val zone = LibyaPrayerEngine.LIBYA_ZONE

        if (settings.morningAdhkarAlert) {
            val dt = day.date.atTime(day.sunrise.plusMinutes(15)).atZone(zone).toInstant().toEpochMilli()
            if (dt > nowMillis + 2_000L) {
                out += PlannedAlarm(
                    requestCode = code++,
                    action = ACTION_WORSHIP_ALERT,
                    triggerAtMillis = dt,
                    titleAr = "أذكار الصباح",
                    subtitleAr = "ابدأ يومك بحصن المسلم وذكر الله"
                )
            }
        }

        if (settings.eveningAdhkarAlert) {
            val dt = day.date.atTime(day.asr.plusMinutes(20)).atZone(zone).toInstant().toEpochMilli()
            if (dt > nowMillis + 2_000L) {
                out += PlannedAlarm(
                    requestCode = code++,
                    action = ACTION_WORSHIP_ALERT,
                    triggerAtMillis = dt,
                    titleAr = "أذكار المساء",
                    subtitleAr = "الوقت المبارك لأذكار المساء حتى المغرب"
                )
            }
        }

        if (settings.fridayKahfAlert && day.date.dayOfWeek == DayOfWeek.FRIDAY) {
            val dt = day.date.atTime(9, 30).atZone(zone).toInstant().toEpochMilli()
            if (dt > nowMillis + 2_000L) {
                out += PlannedAlarm(
                    requestCode = code++,
                    action = ACTION_WORSHIP_ALERT,
                    triggerAtMillis = dt,
                    titleAr = "سورة الكهف والصلاة على النبي",
                    subtitleAr = "نور ما بين الجمعتين — أكثر من الصلاة على الحبيب ﷺ"
                )
            }
        }

        if (settings.qiyamLastThirdAlert) {
            val qiyamTime = day.lastThirdStart
            val qiyamDate = if (qiyamTime.isAfter(day.isha)) day.date else day.date.plusDays(1)
            val dt = qiyamDate.atTime(qiyamTime).atZone(zone).toInstant().toEpochMilli()
            if (dt > nowMillis + 2_000L) {
                out += PlannedAlarm(
                    requestCode = code++,
                    action = ACTION_WORSHIP_ALERT,
                    triggerAtMillis = dt,
                    titleAr = "قيام الليل — الثلث الأخير",
                    subtitleAr = "ساعة النزول الإلهي والاستغفار والوتر"
                )
            }
        }

        // Evening reminders for tomorrow's Sunnah fasting
        val tomorrow = day.date.plusDays(1)
        val tomorrowHijri = HijriCalendarEngine.toHijri(tomorrow, settings.hijriDayOffset)
        val reminderDt = day.date.atTime(20, 30).atZone(zone).toInstant().toEpochMilli()
        if (reminderDt > nowMillis + 2_000L) {
            val isTomorrowWhiteDay = tomorrowHijri.isWhiteDay
            val isTomorrowMonThu = tomorrow.dayOfWeek == DayOfWeek.MONDAY || tomorrow.dayOfWeek == DayOfWeek.THURSDAY
            if (settings.whiteDaysFastingAlert && isTomorrowWhiteDay) {
                out += PlannedAlarm(
                    requestCode = code++,
                    action = ACTION_WORSHIP_ALERT,
                    triggerAtMillis = reminderDt,
                    titleAr = "تذكير صيام الأيام البيض",
                    subtitleAr = "غدًا ${tomorrowHijri.day} ${tomorrowHijri.monthNameAr} — سنة الصيام المستحبة"
                )
            } else if (settings.mondayThursdayFastingAlert && isTomorrowMonThu) {
                val dayName = HijriCalendarEngine.arabicWeekday(tomorrow.dayOfWeek)
                out += PlannedAlarm(
                    requestCode = code++,
                    action = ACTION_WORSHIP_ALERT,
                    triggerAtMillis = reminderDt,
                    titleAr = "تذكير صيام سنة $dayName",
                    subtitleAr = "تُعرض الأعمال على الله — انوِ الصيام الليلة"
                )
            }
        }

        return code
    }

    suspend fun scheduleTenSecondTest(context: Context): Long = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        NidaaNotificationChannels.ensureAll(appCtx)
        val settings = NidaaPreferencesRepository(appCtx).currentSettings()
        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = System.currentTimeMillis() + 10_000L

        val testAlarm = PlannedAlarm(
            requestCode = TEST_REQUEST_CODE,
            action = ACTION_TEST_ADHAN,
            triggerAtMillis = triggerAt,
            titleAr = "اختبار الأذان الحي",
            subtitleAr = "نجح الإيقاظ عبر AlarmClock (${settings.effectiveLocationName})",
            alertMode = PrayerAlertMode.ADHAN.id,
            isFajr = false,
            customUri = settings.customStandardAdhanUri,
            flipToMute = settings.flipToMuteEnabled
        )

        val canUseAlarmClock = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        scheduleSingleAlarmClock(appCtx, alarmManager, testAlarm, canUseAlarmClock)

        val db = NidaaDatabase.getInstance(appCtx)
        db.alarmAuditLogDao().insert(
            AlarmAuditLogEntity(
                timestampMillis = System.currentTimeMillis(),
                eventType = "TEST_SCHEDULED",
                label = "اختبار الأذان بعد 10 ثوانٍ",
                triggerAtMillis = triggerAt,
                status = if (canUseAlarmClock) "ARMED" else "FALLBACK"
            )
        )
        db.alarmAuditLogDao().trimToLatest30()

        triggerAt
    }

    private fun scheduleSingleAlarmClock(
        context: Context,
        alarmManager: AlarmManager,
        item: PlannedAlarm,
        canUseAlarmClock: Boolean
    ): Boolean {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = item.action
            putExtra(EXTRA_PRAYER_ID, item.prayerId)
            putExtra(EXTRA_TITLE, item.titleAr)
            putExtra(EXTRA_SUBTITLE, item.subtitleAr)
            putExtra(EXTRA_ALERT_MODE, item.alertMode)
            putExtra(EXTRA_IS_FAJR, item.isFajr)
            putExtra(EXTRA_CUSTOM_URI, item.customUri)
            putExtra(EXTRA_FLIP_TO_MUTE, item.flipToMute)
            putExtra(EXTRA_TIME_LABEL, item.timeLabel)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            item.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = PendingIntent.getActivity(
            context,
            item.requestCode + 5000,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return runCatching {
            if (canUseAlarmClock) {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(item.triggerAtMillis, showIntent),
                    pi
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    item.triggerAtMillis,
                    pi
                )
            }
            true
        }.getOrDefault(false)
    }

    private fun cancelAllManagedAlarms(context: Context, alarmManager: AlarmManager) {
        val actions = listOf(ACTION_PRAYER_ADHAN, ACTION_PRE_ADHAN, ACTION_IQAMA, ACTION_WORSHIP_ALERT)
        for (code in KNOWN_REQUEST_CODES) {
            for (act in actions) {
                val intent = Intent(context, PrayerAlarmReceiver::class.java).apply { action = act }
                val pi = PendingIntent.getBroadcast(
                    context,
                    code,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pi != null) {
                    runCatching { alarmManager.cancel(pi) }
                    pi.cancel()
                }
            }
        }
    }
}
