package ly.nidaa.app.domain.engine

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit

/**
 * Offline Hijri calendar engine backed by java.time.chrono.HijrahDate (Umm al-Qura)
 * with optional user adjustment (-2..+2 days).
 */
object HijriCalendarEngine {

    val HIJRI_MONTHS_AR = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    val GREGORIAN_MONTHS_AR = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    data class HijriDateInfo(
        val year: Int,
        val month: Int,
        val day: Int,
        val monthNameAr: String,
        val formattedShort: String,
        val formattedFull: String,
        val isWhiteDay: Boolean
    )

    data class CalendarDayCell(
        val gregorian: LocalDate,
        val hijri: HijriDateInfo,
        val isCurrentMonth: Boolean,
        val isToday: Boolean,
        val isFriday: Boolean
    )

    data class IslamicOccasion(
        val id: String,
        val titleAr: String,
        val subtitleAr: String,
        val hijriMonth: Int,
        val hijriDay: Int,
        val gregorianDate: LocalDate,
        val daysRemaining: Long
    )

    private data class OccasionDef(
        val id: String,
        val titleAr: String,
        val subtitleAr: String,
        val month: Int,
        val day: Int
    )

    private val OCCASIONS = listOf(
        OccasionDef("hijri_new_year", "رأس السنة الهجرية", "غرة شهر محرم وبداية العام الهجري الجديد", 1, 1),
        OccasionDef("ashura", "يوم عاشوراء", "صيامه يكفّر السنة الماضية بإذن الله", 1, 10),
        OccasionDef("mawlid", "ذكرى المولد النبوي الشريف", "الثاني عشر من ربيع الأول", 3, 12),
        OccasionDef("isra_miraj", "ليلة الإسراء والمعراج", "السابع والعشرون من رجب", 7, 27),
        OccasionDef("mid_shaban", "ليلة النصف من شعبان", "ليلة فاضلة من أيام الشهر البيض", 8, 15),
        OccasionDef("ramadan_start", "أول أيام شهر رمضان", "شهر الصيام والقيام والقرآن", 9, 1),
        OccasionDef("laylat_al_qadr", "ليلة السابع والعشرين من رمضان", "من أرجى ليالي العشر الأواخر", 9, 27),
        OccasionDef("eid_al_fitr", "عيد الفطر المبارك", "أول أيام شوال", 10, 1),
        OccasionDef("arafah", "يوم عرفة", "صيامه لغير الحاج يكفّر سنتين", 12, 9),
        OccasionDef("eid_al_adha", "عيد الأضحى المبارك", "العاشر من ذي الحجة", 12, 10)
    )

    fun toHijri(date: LocalDate, dayOffset: Int = 0): HijriDateInfo {
        val safeOffset = dayOffset.coerceIn(-2, 2)
        val hd = HijrahDate.from(date).plus(safeOffset.toLong(), ChronoUnit.DAYS)
        val year = hd.get(ChronoField.YEAR)
        val month = hd.get(ChronoField.MONTH_OF_YEAR)
        val day = hd.get(ChronoField.DAY_OF_MONTH)
        val monthName = HIJRI_MONTHS_AR[(month - 1).coerceIn(0, 11)]
        val weekday = arabicWeekday(date.dayOfWeek)
        return HijriDateInfo(
            year = year,
            month = month,
            day = day,
            monthNameAr = monthName,
            formattedShort = "$day $monthName $year هـ",
            formattedFull = "$weekday، $day $monthName $year هـ",
            isWhiteDay = day in 13..15
        )
    }

    fun formatGregorianArabic(date: LocalDate): String {
        val monthName = GREGORIAN_MONTHS_AR[(date.monthValue - 1).coerceIn(0, 11)]
        return "${date.dayOfMonth} $monthName ${date.year}"
    }

    fun arabicWeekday(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "الاثنين"
        DayOfWeek.TUESDAY -> "الثلاثاء"
        DayOfWeek.WEDNESDAY -> "الأربعاء"
        DayOfWeek.THURSDAY -> "الخميس"
        DayOfWeek.FRIDAY -> "الجمعة"
        DayOfWeek.SATURDAY -> "السبت"
        DayOfWeek.SUNDAY -> "الأحد"
    }

    fun buildMonthGrid(
        yearMonth: YearMonth,
        today: LocalDate,
        hijriOffset: Int = 0
    ): List<CalendarDayCell> {
        val firstDay = yearMonth.atDay(1)
        // Week starts on Sunday (index 0) — standard in Libya
        val leadingEmpty = firstDay.dayOfWeek.value % 7
        val start = firstDay.minusDays(leadingEmpty.toLong())
        return (0 until 42).map { index ->
            val d = start.plusDays(index.toLong())
            CalendarDayCell(
                gregorian = d,
                hijri = toHijri(d, hijriOffset),
                isCurrentMonth = d.month == yearMonth.month && d.year == yearMonth.year,
                isToday = d == today,
                isFriday = d.dayOfWeek == DayOfWeek.FRIDAY
            )
        }
    }

    fun upcomingOccasions(today: LocalDate, hijriOffset: Int = 0): List<IslamicOccasion> {
        val safeOffset = hijriOffset.coerceIn(-2, 2)
        val todayHijri = HijrahDate.from(today).plus(safeOffset.toLong(), ChronoUnit.DAYS)
        val currentHijriYear = todayHijri.get(ChronoField.YEAR)

        return OCCASIONS.mapNotNull { def ->
            val candidate = listOf(currentHijriYear, currentHijriYear + 1).firstNotNullOfOrNull { yr ->
                try {
                    val hd = HijrahDate.of(yr, def.month, def.day)
                        .minus(safeOffset.toLong(), ChronoUnit.DAYS)
                    val gDate = LocalDate.from(hd)
                    if (!gDate.isBefore(today)) gDate else null
                } catch (_: Exception) {
                    null
                }
            } ?: return@mapNotNull null

            IslamicOccasion(
                id = def.id,
                titleAr = def.titleAr,
                subtitleAr = def.subtitleAr,
                hijriMonth = def.month,
                hijriDay = def.day,
                gregorianDate = candidate,
                daysRemaining = ChronoUnit.DAYS.between(today, candidate)
            )
        }.sortedBy { it.daysRemaining }
    }
}
