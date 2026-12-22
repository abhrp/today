package com.abhrp.today.domain.location

import com.abhrp.today.domain.model.Place

/**
 * Finds the city and country the device is in. The position itself never leaves the implementation:
 * it goes to the system's geocoder and is neither kept nor logged.
 */
interface PlaceFinder {
  /** Whether the reader lets the app use their approximate location. */
  val isAllowed: Boolean

  /** Null when not allowed, when location is off, or when the place has no name. */
  suspend fun findPlace(): Place?
}
