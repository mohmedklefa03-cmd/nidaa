package ly.nidaa.app.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import ly.nidaa.app.domain.data.LibyanCitiesCatalog
import kotlin.coroutines.resume

sealed class OfflineGpsResult {
    data class Success(
        val latitude: Double,
        val longitude: Double,
        val nearestCityId: String,
        val nearestCityNameAr: String,
        val distanceKm: Double
    ) : OfflineGpsResult()

    data class Failure(val reasonAr: String) : OfflineGpsResult()
}

/**
 * 100% offline location resolver using Android framework LocationManager (GPS/Passive).
 * Zero Play Services, zero network calls.
 */
class OfflineGpsLocator(private val context: Context) {

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(): OfflineGpsResult {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return OfflineGpsResult.Failure("خدمة تحديد الموقع غير متوفرة على هذا الجهاز")

        val isGpsEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val isNetworkEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)

        if (!isGpsEnabled && !isNetworkEnabled) {
            // Try passive/last known anyway in case device cached a valid Libyan fix
            val fallback = getBestLastKnown(locationManager)
            return if (fallback != null) {
                mapLocation(fallback)
            } else {
                OfflineGpsResult.Failure("فعّل خدمة الموقع (GPS) على الجهاز ثم أعد المحاولة")
            }
        }

        val provider = if (isGpsEnabled) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER

        val fresh = withTimeoutOrNull(12_000L) {
            requestSingleFix(locationManager, provider)
        }

        val chosen = fresh ?: getBestLastKnown(locationManager)
            ?: return OfflineGpsResult.Failure("تعذّر التقاط إشارة الموقع حاليًا — تأكد من القرب من نافذة أو اختر مدينتك يدويًا")

        return mapLocation(chosen)
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleFix(
        manager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            try {
                manager.getCurrentLocation(
                    provider,
                    signal,
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    if (cont.isActive) cont.resume(location)
                }
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    runCatching { manager.removeUpdates(this) }
                    if (cont.isActive) cont.resume(location)
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(p: String?, status: Int, extras: android.os.Bundle?) = Unit
                override fun onProviderEnabled(p: String) = Unit
                override fun onProviderDisabled(p: String) = Unit
            }
            cont.invokeOnCancellation { runCatching { manager.removeUpdates(listener) } }
            try {
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnown(manager: LocationManager): Location? {
        val candidates = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }
        return candidates.maxByOrNull { it.time }
    }

    private fun mapLocation(location: Location): OfflineGpsResult {
        val match = LibyanCitiesCatalog.findNearestCity(location.latitude, location.longitude)
        return OfflineGpsResult.Success(
            latitude = location.latitude,
            longitude = location.longitude,
            nearestCityId = match.city.id,
            nearestCityNameAr = match.city.nameAr,
            distanceKm = match.distanceKm
        )
    }
}
