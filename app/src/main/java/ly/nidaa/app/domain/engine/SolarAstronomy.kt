package ly.nidaa.app.domain.engine

import java.time.LocalDate
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * High-precision Jean Meeus / Astronomical Almanac solar ephemeris.
 * Pure Kotlin with zero Android dependencies for deterministic JVM testing.
 */
object SolarAstronomy {

    data class SolarPosition(
        val declinationRad: Double,
        val equationOfTimeHours: Double
    )

    fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + (a / 4)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    fun solarPosition(jd: Double): SolarPosition {
        val d = jd - 2451545.0
        val gDeg = normalizeDegrees(357.529 + 0.98560028 * d)
        val qDeg = normalizeDegrees(280.459 + 0.98564736 * d)
        val gRad = Math.toRadians(gDeg)
        val lDeg = normalizeDegrees(qDeg + 1.915 * sin(gRad) + 0.020 * sin(2.0 * gRad))
        val lRad = Math.toRadians(lDeg)
        val eRad = Math.toRadians(23.439 - 0.00000036 * d)

        val raHours = normalizeHours(Math.toDegrees(atan2(cos(eRad) * sin(lRad), cos(lRad))) / 15.0)
        val declRad = asin((sin(eRad) * sin(lRad)).coerceIn(-1.0, 1.0))

        var eqt = qDeg / 15.0 - raHours
        if (eqt > 12.0) eqt -= 24.0
        if (eqt < -12.0) eqt += 24.0

        return SolarPosition(declinationRad = declRad, equationOfTimeHours = eqt)
    }

    fun solarNoonLocalHour(date: LocalDate, longitude: Double, tzOffsetHours: Double): Double {
        val jdBase = julianDay(date.year, date.monthValue, date.dayOfMonth)
        var t = 12.0
        repeat(2) {
            val pos = solarPosition(jdBase + (t - tzOffsetHours) / 24.0)
            t = 12.0 + tzOffsetHours - (longitude / 15.0) - pos.equationOfTimeHours
        }
        return t
    }

    fun sunAngleLocalHour(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        tzOffsetHours: Double,
        angleDeg: Double,
        approxHour: Double,
        isMorning: Boolean
    ): Double {
        val jdBase = julianDay(date.year, date.monthValue, date.dayOfMonth)
        val latRad = Math.toRadians(latitude)
        var t = approxHour
        repeat(2) {
            val pos = solarPosition(jdBase + (t - tzOffsetHours) / 24.0)
            val noon = 12.0 + tzOffsetHours - (longitude / 15.0) - pos.equationOfTimeHours
            val cosH = (sin(Math.toRadians(angleDeg)) - sin(latRad) * sin(pos.declinationRad)) /
                (cos(latRad) * cos(pos.declinationRad))
            val hHours = Math.toDegrees(acos(cosH.coerceIn(-1.0, 1.0))) / 15.0
            t = if (isMorning) noon - hHours else noon + hHours
        }
        return t
    }

    fun asrLocalHour(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        tzOffsetHours: Double,
        shadowFactor: Double = 1.0
    ): Double {
        val jdBase = julianDay(date.year, date.monthValue, date.dayOfMonth)
        val latRad = Math.toRadians(latitude)
        var t = 15.0
        repeat(2) {
            val pos = solarPosition(jdBase + (t - tzOffsetHours) / 24.0)
            val noon = 12.0 + tzOffsetHours - (longitude / 15.0) - pos.equationOfTimeHours
            val altitudeRad = atan(1.0 / (shadowFactor + tan(abs(latRad - pos.declinationRad))))
            val cosH = (sin(altitudeRad) - sin(latRad) * sin(pos.declinationRad)) /
                (cos(latRad) * cos(pos.declinationRad))
            val hHours = Math.toDegrees(acos(cosH.coerceIn(-1.0, 1.0))) / 15.0
            t = noon + hHours
        }
        return t
    }

    fun sunAltitudeDeg(
        dateTime: ZonedDateTime,
        latitude: Double,
        longitude: Double,
        tzOffsetHours: Double = 2.0
    ): Double {
        val localHours = dateTime.hour + dateTime.minute / 60.0 + dateTime.second / 3600.0
        val jd = julianDay(dateTime.year, dateTime.monthValue, dateTime.dayOfMonth) +
            (localHours - tzOffsetHours) / 24.0
        val pos = solarPosition(jd)
        val noon = 12.0 + tzOffsetHours - (longitude / 15.0) - pos.equationOfTimeHours
        val hourAngleRad = Math.toRadians((localHours - noon) * 15.0)
        val latRad = Math.toRadians(latitude)
        val sinAlt = sin(latRad) * sin(pos.declinationRad) +
            cos(latRad) * cos(pos.declinationRad) * cos(hourAngleRad)
        return Math.toDegrees(asin(sinAlt.coerceIn(-1.0, 1.0)))
    }

    fun normalizeDegrees(angle: Double): Double {
        val mod = angle % 360.0
        return if (mod < 0.0) mod + 360.0 else mod
    }

    private fun normalizeHours(hours: Double): Double {
        val mod = hours % 24.0
        return if (mod < 0.0) mod + 24.0 else mod
    }
}
