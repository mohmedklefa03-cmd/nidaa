package ly.nidaa.app.domain.model

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

enum class PrayerType(
    val id: String,
    val titleAr: String,
    val shortTitleAr: String,
    val isObligatory: Boolean,
    val hasAdhan: Boolean,
    val hasIqama: Boolean
) {
    FAJR_1(
        id = "fajr_1",
        titleAr = "الأذان الأول للفجر",
        shortTitleAr = "ف1",
        isObligatory = false,
        hasAdhan = true,
        hasIqama = false
    ),
    FAJR_2(
        id = "fajr_2",
        titleAr = "الفجر",
        shortTitleAr = "الفجر",
        isObligatory = true,
        hasAdhan = true,
        hasIqama = true
    ),
    SUNRISE(
        id = "sunrise",
        titleAr = "الشروق",
        shortTitleAr = "الشروق",
        isObligatory = false,
        hasAdhan = false,
        hasIqama = false
    ),
    DHUHR(
        id = "dhuhr",
        titleAr = "الظهر",
        shortTitleAr = "الظهر",
        isObligatory = true,
        hasAdhan = true,
        hasIqama = true
    ),
    ASR(
        id = "asr",
        titleAr = "العصر",
        shortTitleAr = "العصر",
        isObligatory = true,
        hasAdhan = true,
        hasIqama = true
    ),
    MAGHRIB(
        id = "maghrib",
        titleAr = "المغرب",
        shortTitleAr = "المغرب",
        isObligatory = true,
        hasAdhan = true,
        hasIqama = true
    ),
    ISHA(
        id = "isha",
        titleAr = "العشاء",
        shortTitleAr = "العشاء",
        isObligatory = true,
        hasAdhan = true,
        hasIqama = true
    );

    fun displayTitle(isFriday: Boolean): String =
        if (this == DHUHR && isFriday) "الجمعة" else titleAr

    fun displayShortTitle(isFriday: Boolean): String =
        if (this == DHUHR && isFriday) "الجمعة" else shortTitleAr

    companion object {
        val ADHAN_PRAYERS: List<PrayerType> = listOf(FAJR_1, FAJR_2, DHUHR, ASR, MAGHRIB, ISHA)
        val FIVE_DAILY: List<PrayerType> = listOf(FAJR_2, DHUHR, ASR, MAGHRIB, ISHA)
        fun fromId(id: String?): PrayerType? = entries.firstOrNull { it.id == id }
    }
}

enum class CalculationPreset(val id: String, val titleAr: String, val subtitleAr: String) {
    LIBYA_MOSQUES(
        id = "libya_mosques",
        titleAr = "تقويم مساجد ليبيا",
        subtitleAr = "مطابق لمؤذن ليبيا: 19.5°/17.5° مع فروق المساجد الرسمية"
    ),
    EGYPTIAN_STANDARD(
        id = "egyptian_standard",
        titleAr = "الهيئة المصرية العامة",
        subtitleAr = "19.5° للفجر و17.5° للعشاء دون إزاحات المساجد الليبية"
    );

    companion object {
        fun fromId(id: String?): CalculationPreset =
            entries.firstOrNull { it.id == id } ?: LIBYA_MOSQUES
    }
}

enum class PrayerAlertMode(val id: String, val labelAr: String) {
    ADHAN("adhan", "أذان"),
    SILENT_NOTIFICATION("silent", "صامت"),
    OFF("off", "إيقاف");

    fun next(): PrayerAlertMode = when (this) {
        ADHAN -> SILENT_NOTIFICATION
        SILENT_NOTIFICATION -> OFF
        OFF -> ADHAN
    }

    companion object {
        fun fromId(id: String?): PrayerAlertMode =
            entries.firstOrNull { it.id == id } ?: ADHAN
    }
}

enum class DayPeriod(val labelAr: String) {
    DAWN("الفجر والسحر"),
    MORNING("الصباح والضحى"),
    NOON("الظهر"),
    AFTERNOON("العصر"),
    SUNSET("الغروب والمغرب"),
    NIGHT("الليل")
}

enum class ThemeMode(val id: String, val labelAr: String) {
    OBSIDIAN_DARK("obsidian", "ليلي سبج"),
    WARM_IVORY_LIGHT("ivory", "عاجي نهاري"),
    SYSTEM("system", "تلقائي");

    companion object {
        fun fromId(id: String?): ThemeMode =
            entries.firstOrNull { it.id == id } ?: OBSIDIAN_DARK
    }
}

enum class LibyaRegion(val id: String, val titleAr: String) {
    EAST("east", "الشرق"),
    WEST("west", "الغرب"),
    SOUTH("south", "الجنوب")
}

data class LibyanCity(
    val id: String,
    val nameAr: String,
    val region: LibyaRegion,
    val latitude: Double,
    val longitude: Double,
    val searchAliases: List<String> = emptyList()
)

data class PrayerOffsets(
    val fajr1: Int = 0,
    val fajr2: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    fun clamped(): PrayerOffsets = PrayerOffsets(
        fajr1 = fajr1.coerceIn(MIN_OFFSET, MAX_OFFSET),
        fajr2 = fajr2.coerceIn(MIN_OFFSET, MAX_OFFSET),
        sunrise = sunrise.coerceIn(MIN_OFFSET, MAX_OFFSET),
        dhuhr = dhuhr.coerceIn(MIN_OFFSET, MAX_OFFSET),
        asr = asr.coerceIn(MIN_OFFSET, MAX_OFFSET),
        maghrib = maghrib.coerceIn(MIN_OFFSET, MAX_OFFSET),
        isha = isha.coerceIn(MIN_OFFSET, MAX_OFFSET)
    )

    fun forPrayer(prayer: PrayerType): Int = when (prayer) {
        PrayerType.FAJR_1 -> fajr1
        PrayerType.FAJR_2 -> fajr2
        PrayerType.SUNRISE -> sunrise
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }

    fun withPrayer(prayer: PrayerType, minutes: Int): PrayerOffsets {
        val m = minutes.coerceIn(MIN_OFFSET, MAX_OFFSET)
        return when (prayer) {
            PrayerType.FAJR_1 -> copy(fajr1 = m)
            PrayerType.FAJR_2 -> copy(fajr2 = m)
            PrayerType.SUNRISE -> copy(sunrise = m)
            PrayerType.DHUHR -> copy(dhuhr = m)
            PrayerType.ASR -> copy(asr = m)
            PrayerType.MAGHRIB -> copy(maghrib = m)
            PrayerType.ISHA -> copy(isha = m)
        }
    }

    val hasAnyAdjustment: Boolean
        get() = fajr1 != 0 || fajr2 != 0 || sunrise != 0 || dhuhr != 0 || asr != 0 || maghrib != 0 || isha != 0

    companion object {
        const val MIN_OFFSET = -10
        const val MAX_OFFSET = 10
    }
}

data class IqamaOffsets(
    val fajr: Int = 20,
    val dhuhr: Int = 15,
    val asr: Int = 15,
    val maghrib: Int = 10,
    val isha: Int = 15
) {
    fun clamped(): IqamaOffsets = IqamaOffsets(
        fajr = fajr.coerceIn(5, 45),
        dhuhr = dhuhr.coerceIn(5, 45),
        asr = asr.coerceIn(5, 45),
        maghrib = maghrib.coerceIn(5, 30),
        isha = isha.coerceIn(5, 45)
    )

    fun forPrayer(prayer: PrayerType): Int? = when (prayer) {
        PrayerType.FAJR_2 -> fajr
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
        PrayerType.FAJR_1, PrayerType.SUNRISE -> null
    }
}

data class ProhibitedWindow(
    val titleAr: String,
    val detailAr: String,
    val start: LocalTime,
    val end: LocalTime,
    val isStrict: Boolean
)

data class DayPrayerTimes(
    val date: LocalDate,
    val fajr1: LocalTime,
    val fajr2: LocalTime,
    val sunrise: LocalTime,
    val dhuhr: LocalTime,
    val asr: LocalTime,
    val maghrib: LocalTime,
    val isha: LocalTime,
    val duhaStart: LocalTime,
    val duhaEnd: LocalTime,
    val midnight: LocalTime,
    val lastThirdStart: LocalTime,
    val prohibitedWindows: List<ProhibitedWindow>
) {
    val isFriday: Boolean
        get() = date.dayOfWeek == DayOfWeek.FRIDAY

    fun timeFor(prayer: PrayerType): LocalTime = when (prayer) {
        PrayerType.FAJR_1 -> fajr1
        PrayerType.FAJR_2 -> fajr2
        PrayerType.SUNRISE -> sunrise
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }

    fun iqamaTimeFor(prayer: PrayerType, offsets: IqamaOffsets): LocalTime? {
        val delta = offsets.forPrayer(prayer) ?: return null
        return timeFor(prayer).plusMinutes(delta.toLong())
    }
}

data class NextPrayerSnapshot(
    val nextPrayer: PrayerType,
    val nextDateTime: ZonedDateTime,
    val previousPrayer: PrayerType,
    val previousDateTime: ZonedDateTime,
    val remaining: Duration,
    val progress: Float,
    val dayPeriod: DayPeriod,
    val isNextTomorrow: Boolean
)
