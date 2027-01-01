package ly.nidaa.app.domain.engine

import ly.nidaa.app.domain.data.LibyanCitiesCatalog
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

object QiblaCalculator {

    const val KAABA_LAT = 21.422487
    const val KAABA_LON = 39.826206

    data class QiblaResult(
        val bearingDegrees: Double,
        val distanceKm: Double
    )

    fun calculate(latitude: Double, longitude: Double): QiblaResult {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val dLon = Math.toRadians(KAABA_LON - longitude)

        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val bearing = SolarAstronomy.normalizeDegrees(Math.toDegrees(atan2(y, x)))
        val distance = LibyanCitiesCatalog.haversineKm(latitude, longitude, KAABA_LAT, KAABA_LON)

        return QiblaResult(
            bearingDegrees = bearing,
            distanceKm = distance
        )
    }
}
