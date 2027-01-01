package ly.nidaa.app.domain.engine

import ly.nidaa.app.domain.model.CalculationPreset
import ly.nidaa.app.domain.model.DayPeriod
import ly.nidaa.app.domain.model.DayPrayerTimes
import ly.nidaa.app.domain.model.NextPrayerSnapshot
import ly.nidaa.app.domain.model.PrayerOffsets
import ly.nidaa.app.domain.model.PrayerType
import ly.nidaa.app.domain.model.ProhibitedWindow
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.roundToInt

/**
 * Verified Libya Awqaf prayer-time engine calibrated against "مؤذن ليبيا".
 *
 * For Shahat (32.8278°N, 21.8622°E) on 2027-01-01 under LIBYA_MOSQUES:
 *   Fajr1=06:05, Fajr=06:20, Sunrise=07:35, Dhuhr=12:40, Asr=15:18, Maghrib=17:41, Isha=19:07
 */
object LibyaPrayerEngine {

    val LIBYA_ZONE: ZoneId = ZoneId.of("Africa/Tripoli")
    private const val LIBYA_TZ_OFFSET_HOURS = 2.0
    private const val FAJR_BASE_ANGLE = -19.5
    private const val ISHA_BASE_ANGLE = -17.5
    private const val SUNRISE_SUNSET_ANGLE = -0.8333

    fun calculateDay(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        preset: CalculationPreset = CalculationPreset.LIBYA_MOSQUES,
        offsets: PrayerOffsets = PrayerOffsets()
    ): DayPrayerTimes {
        val safeOffsets = offsets.clamped()
        val raw = computeRawMinutes(date, latitude, longitude, preset, safeOffsets)

        val nextDate = date.plusDays(1)
        val nextRaw = computeRawMinutes(nextDate, latitude, longitude, preset, safeOffsets)

        val fajr1 = minutesToLocalTime(raw.fajr1Min)
        val fajr2 = minutesToLocalTime(raw.fajr2Min)
        val sunrise = minutesToLocalTime(raw.sunriseMin)
        val dhuhr = minutesToLocalTime(raw.dhuhrMin)
        val asr = minutesToLocalTime(raw.asrMin)
        val maghrib = minutesToLocalTime(raw.maghribMin)
        val isha = minutesToLocalTime(raw.ishaMin)

        // Night runs from today's Maghrib to tomorrow's Fajr2
        val nightDurationMinutes = (24 * 60 - raw.maghribMin) + nextRaw.fajr2Min
        val midnightMin = raw.maghribMin + (nightDurationMinutes / 2.0).roundToInt()
        val lastThirdStartMin = raw.maghribMin + ((nightDurationMinutes * 2.0) / 3.0).roundToInt()

        val duhaStart = sunrise.plusMinutes(15)
        val duhaEnd = dhuhr.minusMinutes(10)

        val prohibitedWindows = listOf(
            ProhibitedWindow(
                titleAr = "عند طلوع الشمس",
                detailAr = "حتى ترتفع قيد رمح (نحو 15 دقيقة بعد الشروق)",
                start = sunrise,
                end = sunrise.plusMinutes(15),
                isStrict = true
            ),
            ProhibitedWindow(
                titleAr = "وقت الزوال (الاستواء)",
                detailAr = "قبيل أذان الظهر بعشر دقائق حتى تزول الشمس",
                start = dhuhr.minusMinutes(10),
                end = dhuhr,
                isStrict = true
            ),
            ProhibitedWindow(
                titleAr = "عند اصفرار الشمس وغروبها",
                detailAr = "نحو 15 دقيقة قبيل أذان المغرب",
                start = maghrib.minusMinutes(15),
                end = maghrib,
                isStrict = true
            ),
            ProhibitedWindow(
                titleAr = "ما بعد الفجر",
                detailAr = "تُكره النافلة المطلقة بعد صلاة الفجر حتى الشروق",
                start = fajr2,
                end = sunrise,
                isStrict = false
            ),
            ProhibitedWindow(
                titleAr = "ما بعد العصر",
                detailAr = "تُكره النافلة المطلقة بعد صلاة العصر حتى قبيل الغروب",
                start = asr,
                end = maghrib.minusMinutes(15),
                isStrict = false
            )
        )

        return DayPrayerTimes(
            date = date,
            fajr1 = fajr1,
            fajr2 = fajr2,
            sunrise = sunrise,
            dhuhr = dhuhr,
            asr = asr,
            maghrib = maghrib,
            isha = isha,
            duhaStart = duhaStart,
            duhaEnd = duhaEnd,
            midnight = minutesToLocalTime(midnightMin),
            lastThirdStart = minutesToLocalTime(lastThirdStartMin),
            prohibitedWindows = prohibitedWindows
        )
    }

    private data class RawMinutes(
        val fajr1Min: Int,
        val fajr2Min: Int,
        val sunriseMin: Int,
        val dhuhrMin: Int,
        val asrMin: Int,
        val maghribMin: Int,
        val ishaMin: Int
    )

    private fun computeRawMinutes(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        preset: CalculationPreset,
        offsets: PrayerOffsets
    ): RawMinutes {
        val tz = LIBYA_TZ_OFFSET_HOURS
        val fajr195Hours = SolarAstronomy.sunAngleLocalHour(
            date = date,
            latitude = latitude,
            longitude = longitude,
            tzOffsetHours = tz,
            angleDeg = FAJR_BASE_ANGLE,
            approxHour = 5.5,
            isMorning = true
        )
        val sunriseHours = SolarAstronomy.sunAngleLocalHour(
            date = date,
            latitude = latitude,
            longitude = longitude,
            tzOffsetHours = tz,
            angleDeg = SUNRISE_SUNSET_ANGLE,
            approxHour = 7.0,
            isMorning = true
        )
        val noonHours = SolarAstronomy.solarNoonLocalHour(
            date = date,
            longitude = longitude,
            tzOffsetHours = tz
        )
        val asrHours = SolarAstronomy.asrLocalHour(
            date = date,
            latitude = latitude,
            longitude = longitude,
            tzOffsetHours = tz,
            shadowFactor = 1.0
        )
        val sunsetHours = SolarAstronomy.sunAngleLocalHour(
            date = date,
            latitude = latitude,
            longitude = longitude,
            tzOffsetHours = tz,
            angleDeg = SUNRISE_SUNSET_ANGLE,
            approxHour = 18.0,
            isMorning = false
        )
        val isha175Hours = SolarAstronomy.sunAngleLocalHour(
            date = date,
            latitude = latitude,
            longitude = longitude,
            tzOffsetHours = tz,
            angleDeg = ISHA_BASE_ANGLE,
            approxHour = 19.5,
            isMorning = false
        )

        return when (preset) {
            CalculationPreset.LIBYA_MOSQUES -> {
                val fajr1 = (fajr195Hours * 60.0).roundToInt() + 5 + offsets.fajr1
                val fajr2 = fajr1 + 15 + offsets.fajr2
                val sunrise = (sunriseHours * 60.0).roundToInt() + offsets.sunrise
                val dhuhr = (noonHours * 60.0).roundToInt() + 4 + offsets.dhuhr
                val asr = (asrHours * 60.0).roundToInt() - 1 + offsets.asr
                val maghrib = (sunsetHours * 60.0).roundToInt() + 4 + offsets.maghrib
                val isha = (isha175Hours * 60.0).roundToInt() + 4 + offsets.isha
                RawMinutes(fajr1, fajr2, sunrise, dhuhr, asr, maghrib, isha)
            }
            CalculationPreset.EGYPTIAN_STANDARD -> {
                val fajr2 = (fajr195Hours * 60.0).roundToInt() + offsets.fajr2
                val fajr1 = fajr2 - 15 + offsets.fajr1
                val sunrise = (sunriseHours * 60.0).roundToInt() + offsets.sunrise
                val dhuhr = (noonHours * 60.0).roundToInt() + offsets.dhuhr
                val asr = (asrHours * 60.0).roundToInt() + offsets.asr
                val maghrib = (sunsetHours * 60.0).roundToInt() + offsets.maghrib
                val isha = (isha175Hours * 60.0).roundToInt() + offsets.isha
                RawMinutes(fajr1, fajr2, sunrise, dhuhr, asr, maghrib, isha)
            }
        }
    }

    fun computeNextPrayerState(
        now: ZonedDateTime,
        today: DayPrayerTimes,
        tomorrow: DayPrayerTimes
    ): NextPrayerSnapshot {
        val zoneNow = now.withZoneSameInstant(LIBYA_ZONE)
        val timeline = listOf(
            PrayerType.FAJR_2 to today.date.atTime(today.fajr2).atZone(LIBYA_ZONE),
            PrayerType.SUNRISE to today.date.atTime(today.sunrise).atZone(LIBYA_ZONE),
            PrayerType.DHUHR to today.date.atTime(today.dhuhr).atZone(LIBYA_ZONE),
            PrayerType.ASR to today.date.atTime(today.asr).atZone(LIBYA_ZONE),
            PrayerType.MAGHRIB to today.date.atTime(today.maghrib).atZone(LIBYA_ZONE),
            PrayerType.ISHA to today.date.atTime(today.isha).atZone(LIBYA_ZONE)
        )

        val upcomingIndex = timeline.indexOfFirst { (_, dt) -> dt.isAfter(zoneNow) }
        val (nextPrayer, nextDt, prevPrayer, prevDt, isTomorrow) = if (upcomingIndex == -1) {
            Quint(
                PrayerType.FAJR_2,
                tomorrow.date.atTime(tomorrow.fajr2).atZone(LIBYA_ZONE),
                PrayerType.ISHA,
                today.date.atTime(today.isha).atZone(LIBYA_ZONE),
                true
            )
        } else if (upcomingIndex == 0) {
            val prevIsha = today.date.minusDays(1).atTime(today.isha).atZone(LIBYA_ZONE)
            Quint(
                timeline[0].first,
                timeline[0].second,
                PrayerType.ISHA,
                prevIsha,
                false
            )
        } else {
            Quint(
                timeline[upcomingIndex].first,
                timeline[upcomingIndex].second,
                timeline[upcomingIndex - 1].first,
                timeline[upcomingIndex - 1].second,
                false
            )
        }

        val totalSec = Duration.between(prevDt, nextDt).seconds.coerceAtLeast(1L)
        val elapsedSec = Duration.between(prevDt, zoneNow).seconds.coerceIn(0L, totalSec)
        val remaining = Duration.between(zoneNow, nextDt).let {
            if (it.isNegative) Duration.ZERO else it
        }

        val period = computeDayPeriod(zoneNow.toLocalTime(), today)
        return NextPrayerSnapshot(
            nextPrayer = nextPrayer,
            nextDateTime = nextDt,
            previousPrayer = prevPrayer,
            previousDateTime = prevDt,
            remaining = remaining,
            progress = (elapsedSec.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f),
            dayPeriod = period,
            isNextTomorrow = isTomorrow
        )
    }

    fun computeDayPeriod(time: LocalTime, today: DayPrayerTimes): DayPeriod = when {
        time.isBefore(today.fajr1) -> DayPeriod.NIGHT
        time.isBefore(today.sunrise) -> DayPeriod.DAWN
        time.isBefore(today.dhuhr) -> DayPeriod.MORNING
        time.isBefore(today.asr) -> DayPeriod.NOON
        time.isBefore(today.maghrib.minusMinutes(15)) -> DayPeriod.AFTERNOON
        time.isBefore(today.isha) -> DayPeriod.SUNSET
        else -> DayPeriod.NIGHT
    }

    private fun minutesToLocalTime(totalMinutes: Int): LocalTime {
        val normalized = ((totalMinutes % 1440) + 1440) % 1440
        return LocalTime.of(normalized / 60, normalized % 60)
    }

    private data class Quint<A, B, C, D, E>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E
    )
}
