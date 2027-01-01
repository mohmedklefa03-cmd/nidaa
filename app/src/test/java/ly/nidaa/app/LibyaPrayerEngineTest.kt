package ly.nidaa.app

import ly.nidaa.app.domain.data.LibyanCitiesCatalog
import ly.nidaa.app.domain.engine.LibyaPrayerEngine
import ly.nidaa.app.domain.model.CalculationPreset
import ly.nidaa.app.domain.model.PrayerOffsets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlin.math.abs

class LibyaPrayerEngineTest {

    /**
     * MANDATORY CALIBRATION ASSERTION against "مؤذن ليبيا":
     * Shahat (32.8278°N, 21.8622°E) on 2027-01-01 (Africa/Tripoli, UTC+2):
     * Fajr1=06:05, Fajr=06:20, Sunrise=07:35, Dhuhr=12:40, Asr=15:18, Maghrib=17:41, Isha=19:07
     */
    @Test
    fun shahat_2027_01_01_matchesOfficialMuadhinLibyaExactly() {
        val shahat = LibyanCitiesCatalog.findById("shahat")
        val day = LibyaPrayerEngine.calculateDay(
            date = LocalDate.of(2027, 1, 1),
            latitude = shahat.latitude,
            longitude = shahat.longitude,
            preset = CalculationPreset.LIBYA_MOSQUES
        )

        assertEquals("Fajr1 mismatch", LocalTime.of(6, 5), day.fajr1)
        assertEquals("Fajr2 mismatch", LocalTime.of(6, 20), day.fajr2)
        assertEquals("Sunrise mismatch", LocalTime.of(7, 35), day.sunrise)
        assertEquals("Dhuhr mismatch", LocalTime.of(12, 40), day.dhuhr)
        assertEquals("Asr mismatch", LocalTime.of(15, 18), day.asr)
        assertEquals("Maghrib mismatch", LocalTime.of(17, 41), day.maghrib)
        assertEquals("Isha mismatch", LocalTime.of(19, 7), day.isha)
        assertEquals("2027-01-01 is Friday", DayOfWeek.FRIDAY, day.date.dayOfWeek)
        assertTrue(day.isFriday)
    }

    @Test
    fun fajrInterval_isAlways15Minutes_acrossCitiesAndSeasons() {
        val dates = listOf(
            LocalDate.of(2027, 1, 1),
            LocalDate.of(2027, 3, 21),
            LocalDate.of(2027, 6, 21),
            LocalDate.of(2027, 9, 23),
            LocalDate.of(2027, 12, 21)
        )
        val cityIds = listOf("shahat", "tripoli", "benghazi", "misrata", "sabha", "kufra", "tobruk", "ghat")

        for (id in cityIds) {
            val city = LibyanCitiesCatalog.findById(id)
            for (d in dates) {
                val res = LibyaPrayerEngine.calculateDay(d, city.latitude, city.longitude)
                val diffMin = Duration.between(res.fajr1, res.fajr2).toMinutes()
                assertEquals("Fajr interval mismatch for $id on $d", 15L, diffMin)
                assertTrue("Order broken for $id on $d", res.fajr1 < res.fajr2)
                assertTrue("Order broken for $id on $d", res.fajr2 < res.sunrise)
                assertTrue("Order broken for $id on $d", res.sunrise < res.dhuhr)
                assertTrue("Order broken for $id on $d", res.dhuhr < res.asr)
                assertTrue("Order broken for $id on $d", res.asr < res.maghrib)
                assertTrue("Order broken for $id on $d", res.maghrib < res.isha)
            }
        }
    }

    @Test
    fun perPrayerOffsets_clampToMinus10Plus10_andShiftCorrectly() {
        val shahat = LibyanCitiesCatalog.findById("shahat")
        val base = LibyaPrayerEngine.calculateDay(LocalDate.of(2027, 1, 1), shahat.latitude, shahat.longitude)
        val adjusted = LibyaPrayerEngine.calculateDay(
            date = LocalDate.of(2027, 1, 1),
            latitude = shahat.latitude,
            longitude = shahat.longitude,
            offsets = PrayerOffsets(dhuhr = 25, maghrib = -30, fajr2 = 2)
        )

        assertEquals(base.dhuhr.plusMinutes(10), adjusted.dhuhr)
        assertEquals(base.maghrib.minusMinutes(10), adjusted.maghrib)
        assertEquals(base.fajr2.plusMinutes(2), adjusted.fajr2)
    }

    @Test
    fun derivedNightTimes_andProhibitedWindows_areComputedProperly() {
        val shahat = LibyanCitiesCatalog.findById("shahat")
        val day = LibyaPrayerEngine.calculateDay(LocalDate.of(2027, 1, 1), shahat.latitude, shahat.longitude)

        assertEquals(day.sunrise.plusMinutes(15), day.duhaStart)
        assertEquals(day.dhuhr.minusMinutes(10), day.duhaEnd)
        assertEquals(5, day.prohibitedWindows.size)
        assertEquals(3, day.prohibitedWindows.count { it.isStrict })

        // Midnight for winter ~17:41 -> ~06:20 (~12h39m night) should be around 00:00..00:02
        val midnightFromMaghrib = if (day.midnight.isAfter(day.maghrib)) {
            Duration.between(day.maghrib, day.midnight).toMinutes()
        } else {
            Duration.between(day.maghrib, LocalTime.MAX).toMinutes() + 1 + day.midnight.hour * 60L + day.midnight.minute
        }
        assertTrue("Expected ~379m to midnight, got $midnightFromMaghrib", abs(midnightFromMaghrib - 380) <= 3)

        // Last third should be around 02:05..02:10
        assertTrue("Expected lastThird around 02:xx, got ${day.lastThirdStart}", day.lastThirdStart.hour == 2)

        // Next prayer snapshot test
        val tomorrow = LibyaPrayerEngine.calculateDay(LocalDate.of(2027, 1, 2), shahat.latitude, shahat.longitude)
        val now = ZonedDateTime.of(2027, 1, 1, 12, 0, 0, 0, LibyaPrayerEngine.LIBYA_ZONE)
        val snap = LibyaPrayerEngine.computeNextPrayerState(now, day, tomorrow)
        assertEquals(40L, snap.remaining.toMinutes())
        assertTrue(snap.progress in 0.0f..1.0f)
    }
}
