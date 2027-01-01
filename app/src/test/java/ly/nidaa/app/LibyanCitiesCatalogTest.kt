package ly.nidaa.app

import ly.nidaa.app.domain.data.LibyanCitiesCatalog
import ly.nidaa.app.domain.model.LibyaRegion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LibyanCitiesCatalogTest {

    @Test
    fun catalog_hasAtLeast70UniqueLibyanCitiesAcrossAllRegions() {
        val cities = LibyanCitiesCatalog.cities
        assertTrue("Expected >= 70 cities, found ${cities.size}", cities.size >= 70)
        assertEquals("City IDs must be unique", cities.size, cities.map { it.id }.toSet().size)
        assertEquals("City Arabic names must be unique", cities.size, cities.map { it.nameAr }.toSet().size)

        assertTrue(cities.count { it.region == LibyaRegion.EAST } >= 20)
        assertTrue(cities.count { it.region == LibyaRegion.WEST } >= 20)
        assertTrue(cities.count { it.region == LibyaRegion.SOUTH } >= 10)

        for (city in cities) {
            assertTrue("Invalid lat for ${city.id}: ${city.latitude}", city.latitude in 19.0..34.0)
            assertTrue("Invalid lon for ${city.id}: ${city.longitude}", city.longitude in 9.0..26.0)
        }
    }

    @Test
    fun search_normalizesArabicHamzaAndTaMarbuta() {
        assertTrue(LibyanCitiesCatalog.search("شحات").any { it.id == "shahat" })
        assertTrue(LibyanCitiesCatalog.search("اجدابيا").any { it.id == "ajdabiya" })
        assertTrue(LibyanCitiesCatalog.search("القبه").any { it.id == "al_qubbah" })
        assertTrue(LibyanCitiesCatalog.search("مصراته").any { it.id == "misrata" })
        assertTrue(LibyanCitiesCatalog.search("أوباري").any { it.id == "ubari" })
        assertTrue(LibyanCitiesCatalog.search("cyrene").any { it.id == "shahat" })
    }

    @Test
    fun nearestCity_findsCorrectLibyanTown() {
        val nearShahat = LibyanCitiesCatalog.findNearestCity(32.830, 21.860)
        assertEquals("shahat", nearShahat.city.id)
        assertTrue(nearShahat.distanceKm < 2.0)

        val nearTripoli = LibyanCitiesCatalog.findNearestCity(32.890, 13.195)
        assertEquals("tripoli", nearTripoli.city.id)

        val nearSabha = LibyanCitiesCatalog.findNearestCity(27.040, 14.430)
        assertEquals("sabha", nearSabha.city.id)
    }
}
