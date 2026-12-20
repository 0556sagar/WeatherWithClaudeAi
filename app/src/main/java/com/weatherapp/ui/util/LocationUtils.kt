package com.weatherapp.ui.util

import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Device ka GPS/network location leta hai, bina Google Play Services ya kisi extra
 * dependency ke (sirf framework LocationManager). Permission pehle check/grant ho chuka
 * hona chahiye, warna null milega.
 */
suspend fun fetchDeviceLocation(context: Context): Pair<Double, Double>? = withContext(Dispatchers.IO) {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)

    // Pehle koi recent "last known" location try karein (turant milta hai, agar maujood ho)
    for (provider in providers) {
        try {
            if (lm.isProviderEnabled(provider)) {
                lm.getLastKnownLocation(provider)?.let { return@withContext it.latitude to it.longitude }
            }
        } catch (e: SecurityException) {
            return@withContext null
        }
    }

    // Kuch na mile to ek nayi fix ke liye thoda wait karein
    val provider = providers.firstOrNull {
        try { lm.isProviderEnabled(it) } catch (e: Exception) { false }
    } ?: return@withContext null

    withTimeoutOrNull(15_000L) {
    suspendCancellableCoroutine<Pair<Double, Double>?> { cont ->
        var listener: LocationListener? = null
        listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                listener?.let { lm.removeUpdates(it) }
                if (cont.isActive) cont.resume(location.latitude to location.longitude)
            }
        }
        try {
            lm.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
        } catch (e: SecurityException) {
            if (cont.isActive) cont.resume(null)
            return@suspendCancellableCoroutine
        }
        cont.invokeOnCancellation { listener?.let { lm.removeUpdates(it) } }
    }
    }
}
