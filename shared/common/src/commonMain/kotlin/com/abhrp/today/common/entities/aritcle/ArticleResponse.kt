package com.abhrp.today.common.entities.aritcle

import kotlinx.datetime.Instant
import kotlinx.datetime.serializers.InstantIso8601Serializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ArticleResponse(
  @SerialName("id")
  val id: String,
  @SerialName("type")
  val type: String,
  @SerialName("headline")
  val title: String,
  @SerialName("subtitle")
  val subTitle: String,
  @SerialName("byline")
  val byline: String,
  @SerialName("body")
  val body: String,
  @SerialName("bodyText")
  val bodyText: String,
  @SerialName("publicationDate")
  @Serializable(with = InstantIso8601Serializer::class)
  val date: Instant,
  @SerialName("lastModified")
  @Serializable(with = InstantIso8601Serializer::class)
  val lastModified: Instant,
  @SerialName("imageUrl")
  val imageUrl: String,
  @SerialName("publication")
  val publication: String,
  @SerialName("sectionName")
  val sectionName: String,
  @SerialName("sectionId")
  val sectionId: String,
)
