package ly.nidaa.app.domain.data

import ly.nidaa.app.domain.model.LibyaRegion
import ly.nidaa.app.domain.model.LibyanCity
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Offline database of 84 Libyan cities and towns spanning East, West, and South Libya.
 */
object LibyanCitiesCatalog {

    const val DEFAULT_CITY_ID = "shahat"

    data class NearestCityMatch(
        val city: LibyanCity,
        val distanceKm: Double
    )

    val cities: List<LibyanCity> = listOf(
        // ==================== EAST (الشرق — برقة والجبل الأخضر) — 35 مدينة وبلدة ====================
        LibyanCity("shahat", "شحات", LibyaRegion.EAST, 32.8278, 21.8622, listOf("Shahat", "Cyrene", "قورينا")),
        LibyanCity("benghazi", "بنغازي", LibyaRegion.EAST, 32.1194, 20.0868, listOf("Benghazi")),
        LibyanCity("al_bayda", "البيضاء", LibyaRegion.EAST, 32.7627, 21.7551, listOf("Al Bayda", "Bayda", "بيضاء")),
        LibyanCity("derna", "درنة", LibyaRegion.EAST, 32.7648, 22.6367, listOf("Derna")),
        LibyanCity("tobruk", "طبرق", LibyaRegion.EAST, 32.0836, 23.9764, listOf("Tobruk")),
        LibyanCity("al_marj", "المرج", LibyaRegion.EAST, 32.4926, 20.8291, listOf("Al Marj", "Barce")),
        LibyanCity("susa", "سوسة", LibyaRegion.EAST, 32.8986, 21.9619, listOf("Susa", "Apollonia")),
        LibyanCity("al_qubbah", "القبة", LibyaRegion.EAST, 32.7568, 22.2424, listOf("Al Qubbah", "Qubba")),
        LibyanCity("al_abraq", "الأبرق", LibyaRegion.EAST, 32.7908, 21.9956, listOf("Al Abraq", "Abraq")),
        LibyanCity("ajdabiya", "أجدابيا", LibyaRegion.EAST, 30.7554, 20.2263, listOf("Ajdabiya")),
        LibyanCity("brega", "البريقة", LibyaRegion.EAST, 30.4062, 19.5739, listOf("Brega", "Marsa Brega")),
        LibyanCity("ras_lanuf", "رأس لانوف", LibyaRegion.EAST, 30.4833, 18.5667, listOf("Ras Lanuf")),
        LibyanCity("al_uqayla", "العقيلة", LibyaRegion.EAST, 30.2569, 19.1994, listOf("El Agheila")),
        LibyanCity("bin_jawad", "بن جواد", LibyaRegion.EAST, 30.8008, 18.0869, listOf("Bin Jawad")),
        LibyanCity("tukra", "توكرة", LibyaRegion.EAST, 32.5333, 20.5775, listOf("Tocra", "Tukra")),
        LibyanCity("tolmeitha", "طلميثة", LibyaRegion.EAST, 32.7128, 20.9467, listOf("Tolmeitha", "Ptolemais")),
        LibyanCity("qaminis", "قمينس", LibyaRegion.EAST, 31.6561, 20.0147, listOf("Qaminis")),
        LibyanCity("suluq", "سلوق", LibyaRegion.EAST, 31.6682, 20.2521, listOf("Suluq")),
        LibyanCity("al_abyar", "الأبيار", LibyaRegion.EAST, 32.1908, 20.5964, listOf("Al Abyar")),
        LibyanCity("massa", "مسة", LibyaRegion.EAST, 32.7528, 21.6228, listOf("Massa")),
        LibyanCity("al_hanaya", "الحنية", LibyaRegion.EAST, 32.8453, 21.5222, listOf("Al Haniyah")),
        LibyanCity("taknis", "تاكنس", LibyaRegion.EAST, 32.4875, 21.1319, listOf("Taknis")),
        LibyanCity("marawah", "مراوة", LibyaRegion.EAST, 32.4867, 21.4044, listOf("Marawah")),
        LibyanCity("slonta", "سلنطة", LibyaRegion.EAST, 32.5892, 21.7125, listOf("Slonta")),
        LibyanCity("qasr_libya", "قصر ليبيا", LibyaRegion.EAST, 32.6331, 21.4047, listOf("Qasr Libya")),
        LibyanCity("al_faydiyah", "الفايدية", LibyaRegion.EAST, 32.6881, 21.9169, listOf("Al Faydiyah")),
        LibyanCity("ras_al_hilal", "رأس الهلال", LibyaRegion.EAST, 32.8783, 22.1778, listOf("Ras Al Hilal")),
        LibyanCity("al_athrun", "الأثرون", LibyaRegion.EAST, 32.8669, 22.2669, listOf("Al Athrun")),
        LibyanCity("umm_ar_rizam", "أم الرزم", LibyaRegion.EAST, 32.5333, 23.0000, listOf("Umm ar Rizam")),
        LibyanCity("musaid", "امساعد", LibyaRegion.EAST, 31.6083, 25.0419, listOf("Musaid", "المساعد")),
        LibyanCity("al_jaghbub", "الجغبوب", LibyaRegion.EAST, 29.7425, 24.5169, listOf("Jaghbub")),
        LibyanCity("jalu", "جالو", LibyaRegion.EAST, 29.0333, 21.5500, listOf("Jalu")),
        LibyanCity("awjilah", "أوجلة", LibyaRegion.EAST, 29.1081, 21.2869, listOf("Awjila")),
        LibyanCity("ajkhira", "اجخرة", LibyaRegion.EAST, 29.2981, 21.3414, listOf("Jakharrah", "جخرة")),
        LibyanCity("bir_al_ashhab", "بئر الأشهب", LibyaRegion.EAST, 31.8350, 24.1600, listOf("Bir al Ashhab")),

        // ==================== WEST (الغرب — طرابلس والجبل الغربي والمنطقة الوسطى) — 34 مدينة وبلدة ====================
        LibyanCity("tripoli", "طرابلس", LibyaRegion.WEST, 32.8872, 13.1913, listOf("Tripoli")),
        LibyanCity("misrata", "مصراتة", LibyaRegion.WEST, 32.3754, 15.0925, listOf("Misrata")),
        LibyanCity("zawiya", "الزاوية", LibyaRegion.WEST, 32.7571, 12.7276, listOf("Zawiya")),
        LibyanCity("sabratha", "صبراتة", LibyaRegion.WEST, 32.7933, 12.4885, listOf("Sabratha")),
        LibyanCity("zuwara", "زوارة", LibyaRegion.WEST, 32.9312, 12.0820, listOf("Zuwara")),
        LibyanCity("zliten", "زليتن", LibyaRegion.WEST, 32.4674, 14.5687, listOf("Zliten")),
        LibyanCity("al_khums", "الخمس", LibyaRegion.WEST, 32.6486, 14.2619, listOf("Al Khums", "Khoms")),
        LibyanCity("sirte", "سرت", LibyaRegion.WEST, 31.2089, 16.5887, listOf("Sirte")),
        LibyanCity("gharyan", "غريان", LibyaRegion.WEST, 32.1722, 13.0203, listOf("Gharyan")),
        LibyanCity("tarhuna", "ترهونة", LibyaRegion.WEST, 32.4350, 13.6332, listOf("Tarhuna")),
        LibyanCity("bani_walid", "بني وليد", LibyaRegion.WEST, 31.7615, 13.9942, listOf("Bani Walid")),
        LibyanCity("yefren", "يفرن", LibyaRegion.WEST, 32.0633, 12.5286, listOf("Yefren", "يفران")),
        LibyanCity("nalut", "نالوت", LibyaRegion.WEST, 31.8685, 10.9812, listOf("Nalut")),
        LibyanCity("tajoura", "تاجوراء", LibyaRegion.WEST, 32.8817, 13.3506, listOf("Tajoura")),
        LibyanCity("janzour", "جنزور", LibyaRegion.WEST, 32.8167, 13.0167, listOf("Janzour")),
        LibyanCity("sorman", "صرمان", LibyaRegion.WEST, 32.7567, 12.5714, listOf("Sorman")),
        LibyanCity("al_ajaylat", "العجيلات", LibyaRegion.WEST, 32.7572, 12.3764, listOf("Ajaylat")),
        LibyanCity("regdalin", "رقدالين", LibyaRegion.WEST, 32.8389, 12.0114, listOf("Regdalin")),
        LibyanCity("al_jumayl", "الجميل", LibyaRegion.WEST, 32.8528, 12.0608, listOf("Jumayl")),
        LibyanCity("zaltan", "زلطن", LibyaRegion.WEST, 32.9469, 11.8664, listOf("Zaltan")),
        LibyanCity("qasr_bin_ghashir", "قصر بن غشير", LibyaRegion.WEST, 32.6778, 13.1731, listOf("Qasr bin Ghashir")),
        LibyanCity("al_aziziyah", "العزيزية", LibyaRegion.WEST, 32.5319, 13.0175, listOf("Aziziyah")),
        LibyanCity("msallata", "مسلاتة", LibyaRegion.WEST, 32.5819, 14.0400, listOf("Msallata")),
        LibyanCity("qasr_al_akhyar", "قصر الأخيار", LibyaRegion.WEST, 32.7356, 13.8442, listOf("Qasr al Akhyar")),
        LibyanCity("tawergha", "تاورغاء", LibyaRegion.WEST, 31.9997, 15.0528, listOf("Tawergha")),
        LibyanCity("al_qarabulli", "القره بوللي", LibyaRegion.WEST, 32.7522, 13.7133, listOf("Garabulli")),
        LibyanCity("zintan", "الزنتان", LibyaRegion.WEST, 31.9316, 12.2529, listOf("Zintan")),
        LibyanCity("jadu", "جادو", LibyaRegion.WEST, 31.9550, 12.0289, listOf("Jadu")),
        LibyanCity("kabaw", "كاباو", LibyaRegion.WEST, 31.8389, 11.3414, listOf("Kabaw")),
        LibyanCity("al_rujban", "الرجبان", LibyaRegion.WEST, 31.9464, 12.1819, listOf("Rujban")),
        LibyanCity("mezda", "مزدة", LibyaRegion.WEST, 31.4450, 12.9800, listOf("Mizdah", "مزده")),
        LibyanCity("badr", "بدر", LibyaRegion.WEST, 32.0219, 11.6131, listOf("Badr")),
        LibyanCity("tiji", "تيجي", LibyaRegion.WEST, 32.0119, 11.3631, listOf("Tiji")),
        LibyanCity("abu_grein", "أبو قرين", LibyaRegion.WEST, 31.4342, 15.2389, listOf("Abu Grein")),

        // ==================== SOUTH (الجنوب — فزان والواحات والكفرة) — 15 مدينة وبلدة ====================
        LibyanCity("sabha", "سبها", LibyaRegion.SOUTH, 27.0377, 14.4283, listOf("Sabha", "Sebha")),
        LibyanCity("kufra", "الكفرة", LibyaRegion.SOUTH, 24.1989, 23.2909, listOf("Kufra", "Al Jawf", "الجوف")),
        LibyanCity("ubari", "أوباري", LibyaRegion.SOUTH, 26.5903, 12.7751, listOf("Ubari")),
        LibyanCity("murzuq", "مرزق", LibyaRegion.SOUTH, 25.9155, 13.9184, listOf("Murzuq")),
        LibyanCity("ghat", "غات", LibyaRegion.SOUTH, 24.9647, 10.1728, listOf("Ghat")),
        LibyanCity("ghadames", "غدامس", LibyaRegion.SOUTH, 30.1337, 9.5007, listOf("Ghadames")),
        LibyanCity("brack", "براك الشاطئ", LibyaRegion.SOUTH, 27.5496, 14.2714, listOf("Brack", "براك")),
        LibyanCity("hun", "هون", LibyaRegion.SOUTH, 29.1268, 15.9477, listOf("Hun", "Hon")),
        LibyanCity("waddan", "ودان", LibyaRegion.SOUTH, 29.1614, 16.1389, listOf("Waddan")),
        LibyanCity("sokna", "سوكنة", LibyaRegion.SOUTH, 29.0672, 15.7839, listOf("Sokna", "سوكنه")),
        LibyanCity("zella", "زلة", LibyaRegion.SOUTH, 28.5500, 17.5500, listOf("Zella", "Zillah")),
        LibyanCity("traghen", "تراغن", LibyaRegion.SOUTH, 25.9250, 14.4167, listOf("Traghen")),
        LibyanCity("umm_al_aranib", "أم الأرانب", LibyaRegion.SOUTH, 26.1333, 14.7167, listOf("Umm al Aranib")),
        LibyanCity("al_qatrun", "القطرون", LibyaRegion.SOUTH, 24.9514, 14.6486, listOf("Qatrun")),
        LibyanCity("tazerbo", "تازربو", LibyaRegion.SOUTH, 25.7000, 21.1333, listOf("Tazerbo"))
    )

    val defaultCity: LibyanCity
        get() = cities.first { it.id == DEFAULT_CITY_ID }

    fun findById(id: String?): LibyanCity =
        cities.firstOrNull { it.id == id } ?: defaultCity

    fun search(query: String, regionFilter: LibyaRegion? = null): List<LibyanCity> {
        val pool = if (regionFilter == null) cities else cities.filter { it.region == regionFilter }
        val normalizedQuery = normalizeArabic(query)
        if (normalizedQuery.isEmpty()) return pool
        return pool.filter { city ->
            normalizeArabic(city.nameAr).contains(normalizedQuery) ||
                city.searchAliases.any { normalizeArabic(it).contains(normalizedQuery) }
        }
    }

    fun normalizeArabic(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input.trim().lowercase()) {
            when (ch) {
                '\u064B', '\u064C', '\u064D', '\u064E', '\u064F', '\u0650', '\u0651', '\u0652', '\u0640' -> continue
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                'ى' -> sb.append('ي')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun findNearestCity(latitude: Double, longitude: Double): NearestCityMatch {
        var bestCity = defaultCity
        var bestDist = Double.MAX_VALUE
        for (city in cities) {
            val d = haversineKm(latitude, longitude, city.latitude, city.longitude)
            if (d < bestDist) {
                bestDist = d
                bestCity = city
            }
        }
        return NearestCityMatch(bestCity, bestDist)
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2.0).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2.0).pow(2)
        val c = 2.0 * asin(sqrt(a.coerceIn(0.0, 1.0)))
        return r * c
    }
}
