package com.abhrp.today.common.entities.news_feed

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewsResponse(
  @SerialName("total")
  val total: Int,
  @SerialName("pages")
  val pages: Int,
  @SerialName("pageSize")
  val pageSize: Int,
  @SerialName("currentPage")
  val currentPage: Int,
  @SerialName("items")
  val newsItems: List<NewsItem>,
)
