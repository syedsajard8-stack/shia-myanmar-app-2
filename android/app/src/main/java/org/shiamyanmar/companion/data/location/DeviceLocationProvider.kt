package org.shiamyanmar.companion.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.shiamyanmar.companion.domain.prayer.CityCatalog
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

sealed interface LocationFetchResult {
    data class Success(
        val latitude: Double,
        val longitude: Double,
        val label: String,
        val timeZoneId: String
    ) : LocationFetchResult

    data object PermissionDenied : LocationFetchResult
    data object LocationServicesDisabled : LocationFetchResult
    data object Unavailable : LocationFetchResult
}

class DeviceLocationProvider(private val context: Context) {

    fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    suspend fun fetchCurrentLocation(): LocationFetchResult {
        if (!hasLocationPermission()) {
            return LocationFetchResult.PermissionDenied
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return LocationFetchResult.Unavailable

        if (!LocationManagerCompat.isLocationEnabled(locationManager)) {
            return LocationFetchResult.LocationServicesDisabled
        }

        val location = getCurrentOrLastKnownLocation(locationManager)
            ?: return LocationFetchResult.Unavailable

        val timeZoneId = TimeZone.getDefault().id
        val label = resolveBestEffortLabel(location.latitude, location.longitude)
            ?: CityCatalog.formatCoordinates(location.latitude, location.longitude)

        return LocationFetchResult.Success(
            latitude = location.latitude,
            longitude = location.longitude,
            label = label,
            timeZoneId = timeZoneId
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentOrLastKnownLocation(locationManager: LocationManager): Location? {
        if (!hasLocationPermission()) return null

        val providers = buildList {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
            if (locationManager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER)) {
                add(LocationManager.PASSIVE_PROVIDER)
            }
        }

        val primaryProvider = providers.firstOrNull() ?: return null

        val fresh = withTimeoutOrNull(8_000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                try {
                    LocationManagerCompat.getCurrentLocation(
                        locationManager,
                        primaryProvider,
                        signal,
                        ContextCompat.getMainExecutor(context)
                    ) { loc ->
                        if (cont.isActive) {
                            cont.resume(loc)
                        }
                    }
                } catch (_: SecurityException) {
                    if (cont.isActive) cont.resume(null)
                } catch (_: IllegalArgumentException) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }

        if (fresh != null) return fresh

        // Offline fallback to most recent cached device fix
        val lastKnown = providers.mapNotNull { provider ->
            runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }

        return lastKnown
    }

    private suspend fun resolveBestEffortLabel(latitude: Double, longitude: Double): String? {
        if (!Geocoder.isPresent()) return null
        return withTimeoutOrNull(2_000L) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        suspendCancellableCoroutine<String?> { cont ->
                            geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                                val address = addresses.firstOrNull()
                                val city = address?.locality ?: address?.subAdminArea ?: address?.adminArea
                                val country = address?.countryName
                                val formatted = listOfNotNull(city, country)
                                    .filter { it.isNotBlank() }
                                    .joinToString(", ")
                                    .takeIf { it.isNotBlank() }
                                if (cont.isActive) cont.resume(formatted)
                            }
                        }
                    } else {
                        null
                    }
                }.getOrNull()
            }
        }
    }
}
