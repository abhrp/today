package com.abhrp.today.common.entities

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewsItem(
  @SerialName("id")
  val id: String,
  @SerialName("type")
  val type: String,
  @SerialName("title")
  val title: String,
  @SerialName("url")
  val url: String,
  @SerialName("publicationDate")
  val date: String,
  @SerialName("imageUrl")
  val imageUrl: String,
  @SerialName("sectionName")
  val sectionName: String,
)
