package ly.nidaa.app

import ly.nidaa.app.domain.data.LibyanCitiesCatalog
import ly.nidaa.app.domain.engine.LibyaPrayerEngine
import ly.nidaa.app.domain.engine.WorshipAccent
import ly.nidaa.app.domain.engine.WorshipActionTarget
import ly.nidaa.app.domain.engine.WorshipContextEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZonedDateTime

class WorshipContextEngineTest {

    @Test
    fun worshipContext_highlightsProhibitedWindow_fridayKahf_morningAndEveningAdhkar() {
        val shahat = LibyanCitiesCatalog.findById("shahat")
        val friday = LocalDate.of(2027, 1, 1) // Friday
        val times = LibyaPrayerEngine.calculateDay(friday, shahat.latitude, shahat.longitude)

        // Strict prohibited window just after sunrise (07:40)
        val atSunrise = ZonedDateTime.of(friday, times.sunrise.plusMinutes(5), LibyaPrayerEngine.LIBYA_ZONE)
        val prohibAction = WorshipContextEngine.computeCurrentAction(atSunrise, times)
        assertEquals(WorshipActionTarget.PROHIBITED_INFO, prohibAction.target)
        assertEquals(WorshipAccent.AMBER_WARNING, prohibAction.accent)

        // Friday morning 09:30 -> Surah Al-Kahf
        val friMorning = ZonedDateTime.of(friday, java.time.LocalTime.of(9, 30), LibyaPrayerEngine.LIBYA_ZONE)
        val kahfAction = WorshipContextEngine.computeCurrentAction(friMorning, times)
        assertTrue(kahfAction.titleAr.contains("الكهف"))

        // Friday after Asr 16:00 -> Hour of response
        val friAfternoon = ZonedDateTime.of(friday, java.time.LocalTime.of(16, 0), LibyaPrayerEngine.LIBYA_ZONE)
        val responseAction = WorshipContextEngine.computeCurrentAction(friAfternoon, times)
        assertTrue(responseAction.titleAr.contains("الاستجابة"))

        // Non-Friday (Saturday 2027-01-02) 06:45 -> Morning Adhkar
        val sat = LocalDate.of(2027, 1, 2)
        val satTimes = LibyaPrayerEngine.calculateDay(sat, shahat.latitude, shahat.longitude)
        val satMorning = ZonedDateTime.of(sat, java.time.LocalTime.of(6, 45), LibyaPrayerEngine.LIBYA_ZONE)
        assertEquals(WorshipActionTarget.ADHKAR_MORNING, WorshipContextEngine.computeCurrentAction(satMorning, satTimes).target)

        // Saturday 16:00 -> Evening Adhkar
        val satEvening = ZonedDateTime.of(sat, java.time.LocalTime.of(16, 0), LibyaPrayerEngine.LIBYA_ZONE)
        assertEquals(WorshipActionTarget.ADHKAR_EVENING, WorshipContextEngine.computeCurrentAction(satEvening, satTimes).target)

        // Last third of night 03:30 -> Qiyam
        val night = ZonedDateTime.of(sat, java.time.LocalTime.of(3, 30), LibyaPrayerEngine.LIBYA_ZONE)
        assertTrue(WorshipContextEngine.computeCurrentAction(night, satTimes).titleAr.contains("قيام الليل"))
    }
}
