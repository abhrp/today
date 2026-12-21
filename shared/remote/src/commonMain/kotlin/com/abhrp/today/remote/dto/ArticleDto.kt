package com.abhrp.today.remote.dto

import com.abhrp.today.domain.model.Article
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The article endpoint's JSON. Field names follow the API, not the app. */
@Serializable
internal data class ArticleDto(
  @SerialName("id") val id: String,
  @SerialName("type") val type: String,
  @SerialName("headline") val headline: String,
  // Optional in the API: absent when the article has no standfirst.
  @SerialName("subtitle") val subtitle: String = "",
  @SerialName("byline") val byline: String = "",
  @SerialName("body") val body: String,
  @SerialName("bodyText") val bodyText: String,
  @SerialName("publicationDate") val publicationDate: Instant,
  @SerialName("lastModified") val lastModified: Instant,
  @SerialName("imageUrl") val imageUrl: String = "",
  @SerialName("publication") val publication: String,
  @SerialName("sectionName") val sectionName: String,
  @SerialName("sectionId") val sectionId: String,
)

internal fun ArticleDto.toDomain() = Article(
  id = id,
  type = type,
  title = headline,
  subtitle = subtitle,
  byline = byline,
  body = body,
  bodyText = bodyText,
  publishedAt = publicationDate,
  lastModified = lastModified,
  imageUrl = imageUrl,
  publication = publication,
  sectionName = sectionName,
  sectionId = sectionId,
)
