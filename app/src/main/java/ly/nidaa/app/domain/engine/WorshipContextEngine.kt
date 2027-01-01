package ly.nidaa.app.domain.engine

import ly.nidaa.app.domain.model.DayPrayerTimes
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime

enum class WorshipActionTarget {
    ADHKAR_MORNING,
    ADHKAR_EVENING,
    ADHKAR_AFTER_PRAYER,
    ADHKAR_SLEEP,
    ADHKAR_DAILY,
    CALENDAR_INFO,
    PROHIBITED_INFO
}

enum class WorshipAccent {
    GOLD,
    TEAL,
    AMBER_WARNING
}

data class WorshipNowAction(
    val titleAr: String,
    val subtitleAr: String,
    val badgeAr: String,
    val target: WorshipActionTarget,
    val accent: WorshipAccent
)

/**
 * Generates the live "أعمال الآن" contextual worship pill based on prayer times,
 * Friday virtues, Hijri White Days, Sunnah fasting, and prohibited prayer windows.
 */
object WorshipContextEngine {

    fun computeCurrentAction(
        now: ZonedDateTime,
        today: DayPrayerTimes,
        hijriOffset: Int = 0
    ): WorshipNowAction {
        val zoneNow = now.withZoneSameInstant(LibyaPrayerEngine.LIBYA_ZONE)
        val time = zoneNow.toLocalTime()
        val date = zoneNow.toLocalDate()
        val tomorrow = date.plusDays(1)
        val tomorrowHijri = HijriCalendarEngine.toHijri(tomorrow, hijriOffset)

        // 1. Strict prohibited prayer window right now
        val strictProhibited = today.prohibitedWindows.firstOrNull {
            it.isStrict && !time.isBefore(it.start) && time.isBefore(it.end)
        }
        if (strictProhibited != null) {
            return WorshipNowAction(
                titleAr = "وقت نهي عن النافلة المطلقة",
                subtitleAr = "${strictProhibited.titleAr} — ${strictProhibited.detailAr}",
                badgeAr = "تنبيه فقهي",
                target = WorshipActionTarget.PROHIBITED_INFO,
                accent = WorshipAccent.AMBER_WARNING
            )
        }

        // 2. Last third of night / Qiyam (before Fajr1)
        val isLastThird = time.isBefore(today.fajr1) || !time.isBefore(today.lastThirdStart)
        if (isLastThird && (time.isBefore(today.fajr1) || today.lastThirdStart.isAfter(today.isha))) {
            return WorshipNowAction(
                titleAr = "وقت قيام الليل والدعاء المستجاب",
                subtitleAr = "الثلث الأخير من الليل — اغتنم ركعات الوتر والاستغفار",
                badgeAr = "السحر",
                target = WorshipActionTarget.ADHKAR_DAILY,
                accent = WorshipAccent.TEAL
            )
        }

        // 3. Friday special virtues
        if (date.dayOfWeek == DayOfWeek.FRIDAY) {
            if (!time.isBefore(today.asr) && time.isBefore(today.maghrib)) {
                return WorshipNowAction(
                    titleAr = "ساعة الاستجابة يوم الجمعة",
                    subtitleAr = "آخر ساعة بعد العصر — أكثر من الدعاء والصلاة على النبي",
                    badgeAr = "الجمعة",
                    target = WorshipActionTarget.ADHKAR_EVENING,
                    accent = WorshipAccent.GOLD
                )
            }
            if (!time.isBefore(today.fajr2) && time.isBefore(today.dhuhr)) {
                return WorshipNowAction(
                    titleAr = "سورة الكهف والصلاة على النبي",
                    subtitleAr = "نور ما بين الجمعتين — وأذكار الصباح الآن",
                    badgeAr = "الجمعة",
                    target = WorshipActionTarget.ADHKAR_MORNING,
                    accent = WorshipAccent.GOLD
                )
            }
        }

        // 4. Morning Adhkar window (Fajr2 .. Duha start + 90m)
        if (!time.isBefore(today.fajr2) && time.isBefore(today.duhaStart.plusMinutes(60))) {
            return WorshipNowAction(
                titleAr = "أذكار الصباح",
                subtitleAr = "حصن يومك بالأذكار المأثورة بعد الفجر وحتى طلوع الشمس",
                badgeAr = "أعمال الآن",
                target = WorshipActionTarget.ADHKAR_MORNING,
                accent = WorshipAccent.GOLD
            )
        }

        // 5. Duha prayer window
        if (!time.isBefore(today.duhaStart) && time.isBefore(today.duhaEnd)) {
            return WorshipNowAction(
                titleAr = "صلاة الضحى (صلاة الأوابين)",
                subtitleAr = "أقلها ركعتان وتُجزئ صدقة عن كل سلامى من جسدك",
                badgeAr = "نافلة",
                target = WorshipActionTarget.ADHKAR_DAILY,
                accent = WorshipAccent.TEAL
            )
        }

        // 6. Evening Adhkar window (Asr .. Maghrib + 45m)
        if (!time.isBefore(today.asr) && time.isBefore(today.maghrib.plusMinutes(45))) {
            return WorshipNowAction(
                titleAr = "أذكار المساء",
                subtitleAr = "وقتها المبارك بين العصر والمغرب حتى أول الليل",
                badgeAr = "أعمال الآن",
                target = WorshipActionTarget.ADHKAR_EVENING,
                accent = WorshipAccent.GOLD
            )
        }

        // 7. Evening reminder for tomorrow's Sunnah fasting (Mon/Thu or White Days)
        if (!time.isBefore(today.isha)) {
            val isTomorrowMonOrThu = tomorrow.dayOfWeek == DayOfWeek.MONDAY || tomorrow.dayOfWeek == DayOfWeek.THURSDAY
            val isTomorrowWhiteDay = tomorrowHijri.isWhiteDay
            if (isTomorrowWhiteDay) {
                return WorshipNowAction(
                    titleAr = "غدًا من الأيام البيض (${tomorrowHijri.day} ${tomorrowHijri.monthNameAr})",
                    subtitleAr = "سنة مستحبة — انوِ الصيام ولا تنسَ أذكار النوم",
                    badgeAr = "صيام سنة",
                    target = WorshipActionTarget.CALENDAR_INFO,
                    accent = WorshipAccent.TEAL
                )
            }
            if (isTomorrowMonOrThu) {
                val dayName = HijriCalendarEngine.arabicWeekday(tomorrow.dayOfWeek)
                return WorshipNowAction(
                    titleAr = "غدًا صيام سنة $dayName",
                    subtitleAr = "تُعرض الأعمال على الله الاثنين والخميس — وأذكار النوم الآن",
                    badgeAr = "صيام سنة",
                    target = WorshipActionTarget.ADHKAR_SLEEP,
                    accent = WorshipAccent.TEAL
                )
            }
            return WorshipNowAction(
                titleAr = "أذكار النوم والوتر",
                subtitleAr = "اختم يومك بذكر الله وآية الكرسي والمعوذات",
                badgeAr = "المساء",
                target = WorshipActionTarget.ADHKAR_SLEEP,
                accent = WorshipAccent.GOLD
            )
        }

        // 8. Default post-prayer / daytime remembrance
        val postPrayerWindow = listOf(today.dhuhr, today.maghrib).any { pTime ->
            !time.isBefore(pTime) && time.isBefore(pTime.plusMinutes(40))
        }
        return if (postPrayerWindow) {
            WorshipNowAction(
                titleAr = "أذكار بعد الصلاة",
                subtitleAr = "الاستغفار والتسبيح والتحميد والتكبير دبر المكتوبة",
                badgeAr = "أعمال الآن",
                target = WorshipActionTarget.ADHKAR_AFTER_PRAYER,
                accent = WorshipAccent.TEAL
            )
        } else {
            WorshipNowAction(
                titleAr = "الأذكار اليومية والاستغفار",
                subtitleAr = "رطّب لسانك بذكر الله والصلاة على النبي صلى الله عليه وسلم",
                badgeAr = "أعمال الآن",
                target = WorshipActionTarget.ADHKAR_DAILY,
                accent = WorshipAccent.TEAL
            )
        }
    }

    fun isInTimeRange(time: LocalTime, start: LocalTime, end: LocalTime): Boolean =
        if (!end.isBefore(start)) {
            !time.isBefore(start) && time.isBefore(end)
        } else {
            !time.isBefore(start) || time.isBefore(end)
        }
}
