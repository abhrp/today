package com.abhrp.today.domain.model

import kotlin.time.Instant
import kotlinx.datetime.LocalDate

/** One entry of the news feed. */
data class NewsItem(
  /** Feed entry id; unique within the feed. */
  val itemId: String,
  /** Id of the article this entry opens ([Article.id]). */
  val articleId: String,
  val type: String,
  val title: String,
  val url: String,
  val publishedAt: Instant,
  val imageUrl: String,
  val sectionName: String,
)

/** One page of the feed, in the order the server returned it. */
data class FeedPage(
  val pageNo: Int,
  val items: List<NewsItem>,
)

/** Which feed page to load and for which days. */
data class FeedQuery(
  val pageNo: Int,
  val from: LocalDate,
  val to: LocalDate,
  val pageSize: Int = DEFAULT_PAGE_SIZE,
) {
  companion object {
    const val DEFAULT_PAGE_SIZE = 20
  }
}
