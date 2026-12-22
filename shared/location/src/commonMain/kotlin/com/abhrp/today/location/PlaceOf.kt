package com.abhrp.today.location

import com.abhrp.today.domain.model.Place

/** What geocoders return, reduced to what the news API accepts; null when nothing is left. */
internal fun placeOf(city: String?, countryCode: String?): Place? {
  val validCity = city?.trim()?.takeIf { it.length >= 2 }
  val validCountry = countryCode?.trim()?.uppercase()?.takeIf { it.length == 2 }
  if (validCity == null && validCountry == null) return null
  return Place(validCity, validCountry)
}
