package com.example.staffnest.network

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds

fun tieneUbicacionPrecisa(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
}

@SuppressLint("MissingPermission")
suspend fun obtenerUbicacion(context: Context): Location? {
    if (!tieneUbicacionPrecisa(context)) return null

    val manager = context.getSystemService(
        Context.LOCATION_SERVICE
    ) as? LocationManager ?: return null

    if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
        return null
    }

    return withTimeoutOrNull(20.seconds) {
        suspendCancellableCoroutine { continuacion ->
            val cancelacion = CancellationSignal()

            continuacion.invokeOnCancellation {
                cancelacion.cancel()
            }

            try {
                manager.getCurrentLocation(
                    LocationManager.GPS_PROVIDER,
                    cancelacion,
                    ContextCompat.getMainExecutor(context)
                ) { ubicacion ->
                    if (continuacion.isActive) {
                        continuacion.resume(ubicacion)
                    }
                }
            } catch (_: Exception) {
                if (continuacion.isActive) {
                    continuacion.resume(null)
                }
            }
        }
    }
}