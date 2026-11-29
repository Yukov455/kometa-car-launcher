package dev.kometa.launcher.data.speed

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat
import dev.kometa.launcher.domain.repository.SpeedRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class GpsSpeedRepository(context: Context) : SpeedRepository {
    private val appContext = context.applicationContext

    @SuppressLint("MissingPermission")
    override fun observe(): Flow<Int?> = callbackFlow {
        val manager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (manager == null) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }
        val listener = LocationListener { location ->
            val speed = if (location.hasSpeed()) {
                (location.speed * 3.6f).roundToInt().coerceAtLeast(0)
            } else {
                null
            }
            trySend(speed)
        }
        var registered = false

        fun register(): Boolean {
            if (registered || !hasLocation()) return registered
            val provider = when {
                runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
                    LocationManager.GPS_PROVIDER
                runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
                    LocationManager.NETWORK_PROVIDER
                else -> null
            } ?: return false
            return try {
                manager.requestLocationUpdates(provider, 1_000L, 0f, listener, Looper.getMainLooper())
                val last = runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
                if (last != null && last.hasSpeed()) {
                    trySend((last.speed * 3.6f).roundToInt().coerceAtLeast(0))
                }
                registered = true
                true
            } catch (error: SecurityException) {
                trySend(null)
                false
            } catch (error: IllegalArgumentException) {
                trySend(null)
                false
            }
        }

        if (!register()) trySend(null)
        val retry = launch {
            while (isActive && !registered) {
                delay(2_000)
                register()
            }
        }
        awaitClose {
            retry.cancel()
            if (registered) runCatching { manager.removeUpdates(listener) }
        }
    }

    private fun hasLocation(): Boolean {
        val fine = ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }
}
