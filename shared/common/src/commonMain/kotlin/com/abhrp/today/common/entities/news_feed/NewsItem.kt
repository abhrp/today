package com.abhrp.today.common.entities.news_feed

import kotlinx.datetime.Instant
import kotlinx.datetime.serializers.InstantIso8601Serializer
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
  @Serializable(with = InstantIso8601Serializer::class)
  val date: Instant,
  @SerialName("imageUrl")
  val imageUrl: String,
  @SerialName("sectionName")
  val sectionName: String,
)
