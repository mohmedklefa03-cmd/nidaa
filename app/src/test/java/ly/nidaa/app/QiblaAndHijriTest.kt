package ly.nidaa.app

import ly.nidaa.app.domain.data.LibyanCitiesCatalog
import ly.nidaa.app.domain.engine.HijriCalendarEngine
import ly.nidaa.app.domain.engine.QiblaCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.abs

class QiblaAndHijriTest {

    @Test
    fun qiblaBearing_isAccurateForMajorLibyanCities() {
        val shahat = LibyanCitiesCatalog.findById("shahat")
        val shahatQ = QiblaCalculator.calculate(shahat.latitude, shahat.longitude)
        assertTrue("Shahat Qibla should be ~121.09°, got ${shahatQ.bearingDegrees}", abs(shahatQ.bearingDegrees - 121.09) < 0.5)
        assertTrue("Shahat distance ~2178 km, got ${shahatQ.distanceKm}", abs(shahatQ.distanceKm - 2178.3) < 10.0)

        val tripoli = LibyanCitiesCatalog.findById("tripoli")
        val tripoliQ = QiblaCalculator.calculate(tripoli.latitude, tripoli.longitude)
        assertTrue("Tripoli Qibla should be ~109.17°, got ${tripoliQ.bearingDegrees}", abs(tripoliQ.bearingDegrees - 109.17) < 0.5)

        val benghazi = LibyanCitiesCatalog.findById("benghazi")
        val benghaziQ = QiblaCalculator.calculate(benghazi.latitude, benghazi.longitude)
        assertTrue("Benghazi Qibla should be ~116.47°, got ${benghaziQ.bearingDegrees}", abs(benghaziQ.bearingDegrees - 116.47) < 0.5)

        val sabha = LibyanCitiesCatalog.findById("sabha")
        val sabhaQ = QiblaCalculator.calculate(sabha.latitude, sabha.longitude)
        assertTrue("Sabha Qibla should be ~98.12°, got ${sabhaQ.bearingDegrees}", abs(sabhaQ.bearingDegrees - 98.12) < 0.5)
    }

    @Test
    fun hijriCalendar_buildsMonthGrid_andUpcomingOccasions() {
        val today = LocalDate.of(2027, 1, 1)
        val info = HijriCalendarEngine.toHijri(today, dayOffset = 0)
        assertTrue(info.year in 1447..1449)
        assertTrue(info.month in 1..12)
        assertTrue(info.day in 1..30)
        assertTrue(info.formattedFull.contains("الجمعة"))

        val shifted = HijriCalendarEngine.toHijri(today, dayOffset = 1)
        assertTrue(shifted.day != info.day || shifted.month != info.month)

        val grid = HijriCalendarEngine.buildMonthGrid(YearMonth.of(2027, 1), today)
        assertEquals(42, grid.size)
        assertEquals(1, grid.count { it.isToday })

        val occasions = HijriCalendarEngine.upcomingOccasions(today)
        assertTrue(occasions.size >= 8)
        assertTrue(occasions.all { it.daysRemaining >= 0 })
    }
}
