package com.abhrp.today.ui.core.permission

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.darwin.NSObject

@Composable
actual fun rememberLocationPermissionRequest(onAnswer: (isAllowed: Boolean) -> Unit): () -> Unit {
  val currentOnAnswer by rememberUpdatedState(onAnswer)
  val request = remember { LocationPermissionRequest { currentOnAnswer(it) } }
  return request::start
}

private class LocationPermissionRequest(
  private val onAnswer: (isAllowed: Boolean) -> Unit,
) : NSObject(), CLLocationManagerDelegateProtocol {
  private val manager = CLLocationManager()
  private var isWaiting = false

  fun start() {
    isWaiting = true
    manager.delegate = this
    if (manager.authorizationStatus == kCLAuthorizationStatusNotDetermined) {
      manager.requestWhenInUseAuthorization()
    } else {
      answer()
    }
  }

  // Also called when the delegate is set, before the reader has answered.
  override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
    if (manager.authorizationStatus != kCLAuthorizationStatusNotDetermined) answer()
  }

  private fun answer() {
    if (!isWaiting) return
    isWaiting = false
    val status = manager.authorizationStatus
    onAnswer(status == kCLAuthorizationStatusAuthorizedWhenInUse || status == kCLAuthorizationStatusAuthorizedAlways)
  }
}
