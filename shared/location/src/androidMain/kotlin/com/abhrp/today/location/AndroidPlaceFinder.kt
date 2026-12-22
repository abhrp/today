package com.abhrp.today.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.location.PlaceFinder
import com.abhrp.today.domain.model.Place
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class AndroidPlaceFinder(private val context: Context) : PlaceFinder {
  override val isAllowed: Boolean
    get() = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED

  override suspend fun findPlace(): Place? {
    if (!isAllowed || !Geocoder.isPresent()) return null
    return try {
      withTimeoutOrNull(TIMEOUT) { findLocation()?.let { findAddress(it) }?.toPlace() }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      // Only the type: the message could contain the position.
      AppLogger.e("Finding the place failed: ${e::class.simpleName}")
      null
    }
  }

  @SuppressLint("MissingPermission") // findPlace checks it.
  private suspend fun findLocation(): Location? {
    val manager = context.getSystemService(LocationManager::class.java) ?: return null
    val provider = providers().firstOrNull {
      LocationManagerCompat.hasProvider(manager, it) && manager.isProviderEnabled(it)
    } ?: return null
    manager.getLastKnownLocation(provider)?.takeIf { it.isRecent() }?.let { return it }
    return suspendCancellableCoroutine { continuation ->
      val signal = CancellationSignal()
      continuation.invokeOnCancellation { signal.cancel() }
      LocationManagerCompat.getCurrentLocation(manager, provider, signal, Runnable::run) { location ->
        if (continuation.isActive) continuation.resume(location)
      }
    }
  }

  private fun providers() = buildList {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
    add(LocationManager.NETWORK_PROVIDER)
  }

  private fun Location.isRecent() =
    (SystemClock.elapsedRealtimeNanos() - elapsedRealtimeNanos).nanoseconds < MAX_LOCATION_AGE

  private suspend fun findAddress(location: Location): Address? {
    // The news API knows places by their English names.
    val geocoder = Geocoder(context, Locale.ENGLISH)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      return suspendCancellableCoroutine { continuation ->
        geocoder.getFromLocation(location.latitude, location.longitude, 1, object : Geocoder.GeocodeListener {
          override fun onGeocode(addresses: List<Address>) {
            if (continuation.isActive) continuation.resume(addresses.firstOrNull())
          }

          override fun onError(errorMessage: String?) {
            if (continuation.isActive) continuation.resume(null)
          }
        })
      }
    }
    return withContext(Dispatchers.IO) {
      @Suppress("DEPRECATION") // Its replacement needs Android 13.
      geocoder.getFromLocation(location.latitude, location.longitude, 1)?.firstOrNull()
    }
  }

  private fun Address.toPlace() = placeOf(city = locality ?: subAdminArea ?: adminArea, countryCode = countryCode)

  private companion object {
    val TIMEOUT = 20.seconds
    val MAX_LOCATION_AGE = 1.hours
  }
}
