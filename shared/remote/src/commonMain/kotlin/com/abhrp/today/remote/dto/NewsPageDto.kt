package com.abhrp.today.remote.dto

import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.NewsItem
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The news endpoint's JSON. Field names follow the API, not the app. */
@Serializable
internal data class NewsPageDto(
  @SerialName("total") val total: Int,
  @SerialName("pages") val pages: Int,
  @SerialName("pageSize") val pageSize: Int,
  @SerialName("currentPage") val currentPage: Int,
  @SerialName("items") val items: List<NewsItemDto>,
)

@Serializable
internal data class NewsItemDto(
  @SerialName("itemId") val itemId: String,
  @SerialName("id") val id: String,
  @SerialName("type") val type: String,
  @SerialName("title") val title: String,
  @SerialName("url") val url: String,
  @SerialName("publicationDate") val publicationDate: Instant,
  @SerialName("imageUrl") val imageUrl: String,
  @SerialName("sectionName") val sectionName: String,
)

internal fun NewsPageDto.toDomain() = FeedPage(pageNo = currentPage, items = items.map { it.toDomain() }, totalPages = pages)

internal fun NewsItemDto.toDomain() = NewsItem(
  itemId = itemId,
  articleId = id,
  type = type,
  title = title,
  url = url,
  publishedAt = publicationDate,
  imageUrl = imageUrl,
  sectionName = sectionName,
)
