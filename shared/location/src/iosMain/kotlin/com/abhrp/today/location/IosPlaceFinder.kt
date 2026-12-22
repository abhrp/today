package com.abhrp.today.location

import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.location.PlaceFinder
import com.abhrp.today.domain.model.Place
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import platform.CoreLocation.CLGeocoder
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.CLPlacemark
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLLocationAccuracyReduced
import platform.Foundation.NSError
import platform.Foundation.NSLocale
import platform.darwin.NSObject

class IosPlaceFinder : PlaceFinder {
  override val isAllowed: Boolean
    get() = CLLocationManager().authorizationStatus.let {
      it == kCLAuthorizationStatusAuthorizedWhenInUse || it == kCLAuthorizationStatusAuthorizedAlways
    }

  // Managers only keep weak references to their delegates, so running ones are held here.
  private val delegates = mutableSetOf<LocationDelegate>()

  // Core Location reports back on the thread that asked, which needs a run loop: the main thread.
  override suspend fun findPlace(): Place? = withContext(Dispatchers.Main) {
    if (!isAllowed) return@withContext null
    withTimeoutOrNull(TIMEOUT) { findLocation()?.let { findPlacemark(it) } }
      ?.let { placeOf(city = it.locality ?: it.administrativeArea, countryCode = it.ISOcountryCode) }
  }

  private suspend fun findLocation(): CLLocation? {
    val manager = CLLocationManager()
    val delegate = LocationDelegate()
    delegates += delegate
    return try {
      suspendCancellableCoroutine { continuation ->
        delegate.continuation = continuation
        manager.delegate = delegate
        manager.desiredAccuracy = kCLLocationAccuracyReduced
        manager.requestLocation()
      }
    } finally {
      manager.stopUpdatingLocation()
      manager.delegate = null
      delegates -= delegate
    }
  }

  private suspend fun findPlacemark(location: CLLocation): CLPlacemark? {
    val geocoder = CLGeocoder()
    return suspendCancellableCoroutine { continuation ->
      continuation.invokeOnCancellation { geocoder.cancelGeocode() }
      // The news API knows places by their English names.
      geocoder.reverseGeocodeLocation(location, preferredLocale = NSLocale("en_US")) { placemarks, error ->
        if (error != null) AppLogger.e("Naming the place failed: ${error.domain} ${error.code}")
        if (continuation.isActive) continuation.resume(placemarks?.firstOrNull() as? CLPlacemark)
      }
    }
  }

  private class LocationDelegate : NSObject(), CLLocationManagerDelegateProtocol {
    var continuation: CancellableContinuation<CLLocation?>? = null

    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
      finish(didUpdateLocations.lastOrNull() as? CLLocation)
    }

    override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
      AppLogger.e("Finding the location failed: ${didFailWithError.domain} ${didFailWithError.code}")
      finish(null)
    }

    private fun finish(location: CLLocation?) {
      continuation?.takeIf { it.isActive }?.resume(location)
    }
  }

  private companion object {
    val TIMEOUT = 20.seconds
  }
}
