package com.abhrp.today.common.entities.news_feed

import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewsItem(
  @SerialName("itemId")
  val itemId: String,
  @SerialName("id")
  val id: String,
  @SerialName("type")
  val type: String,
  @SerialName("title")
  val title: String,
  @SerialName("url")
  val url: String,
  @SerialName("publicationDate")
  val date: Instant,
  @SerialName("imageUrl")
  val imageUrl: String,
  @SerialName("sectionName")
  val sectionName: String,
)
