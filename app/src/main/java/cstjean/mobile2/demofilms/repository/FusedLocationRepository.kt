package cstjean.mobile2.demofilms.repository

import android.annotation.SuppressLint
import android.location.Location
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FusedLocationRepository(
    private val client: FusedLocationProviderClient
) {
    @SuppressLint("MissingPermission")
    fun positions(): Flow<Location> = callbackFlow {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10_000L
        )
            .setMinUpdateIntervalMillis(5_000L)
            .setMinUpdateDistanceMeters(20f)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { trySend(it) }
            }
        }

        Log.d("Localisation", "Démarrage des mises à jour")
        client.requestLocationUpdates(request, callback, Looper.getMainLooper())

        awaitClose {
            Log.d("Localisation", "Arrêt des mises à jour")
            client.removeLocationUpdates(callback)
        }
    }
}
