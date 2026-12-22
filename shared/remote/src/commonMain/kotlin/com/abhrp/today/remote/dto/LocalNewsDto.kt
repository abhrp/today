package com.abhrp.today.remote.dto

import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.LocalNews
import com.abhrp.today.domain.model.PlaceMatch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The location endpoint's JSON: a feed page plus the place it is about. */
@Serializable
internal data class LocalNewsDto(
  @SerialName("location") val location: LocationDto,
  @SerialName("pages") val pages: Int,
  @SerialName("currentPage") val currentPage: Int,
  @SerialName("items") val items: List<NewsItemDto>,
)

@Serializable
internal data class LocationDto(
  @SerialName("name") val name: String,
  @SerialName("matchedBy") val matchedBy: String,
)

internal fun LocalNewsDto.toDomain() = LocalNews(
  placeName = location.name,
  match = when (location.matchedBy) {
    "city" -> PlaceMatch.CITY
    "country" -> PlaceMatch.COUNTRY
    // "text", and anything new: the wording for it promises least.
    else -> PlaceMatch.MENTION
  },
  page = FeedPage(pageNo = currentPage, items = items.toStories(), totalPages = pages),
)
