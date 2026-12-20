package com.abhrp.today.common.entities.aritcle

import kotlin.time.Instant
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
  // Optional in the API: absent when the article has no standfirst.
  @SerialName("subtitle")
  val subTitle: String = "",
  @SerialName("byline")
  val byline: String = "",
  @SerialName("body")
  val body: String,
  @SerialName("bodyText")
  val bodyText: String,
  @SerialName("publicationDate")
  val date: Instant,
  @SerialName("lastModified")
  val lastModified: Instant,
  @SerialName("imageUrl")
  val imageUrl: String = "",
  @SerialName("publication")
  val publication: String,
  @SerialName("sectionName")
  val sectionName: String,
  @SerialName("sectionId")
  val sectionId: String,
)
