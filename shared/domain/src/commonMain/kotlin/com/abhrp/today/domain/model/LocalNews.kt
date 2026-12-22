package com.abhrp.today.domain.model

import kotlin.time.Instant

/** Roughly where the reader is. At least one of the two is known. */
data class Place(
  /** English name. */
  val city: String?,
  /** Two-letter ISO 3166-1 code. */
  val countryCode: String?,
)

/** A [place] and when it was looked up. */
data class KnownPlace(val place: Place, val foundAt: Instant)

/** What the server could offer for a place, best first. */
enum class PlaceMatch {
  CITY,
  COUNTRY,

  /** No topic for the place, only stories that mention its name. */
  MENTION,
}

/** A page of stories about [placeName], which is the city or, when that has none, the country. */
data class LocalNews(
  val placeName: String,
  val match: PlaceMatch,
  val page: FeedPage,
)

/** Whether the reader wants local news. Nothing is looked up before they say yes. */
enum class LocalNewsChoice { UNDECIDED, ON, OFF }
