package com.abhrp.today.domain.model

import kotlin.time.Instant
import kotlinx.datetime.LocalDate

/** One entry of the news feed. */
data class NewsItem(
  /**
   * Id of this entry in the local feed cache. The server makes a new one for every response, so
   * compare stories by [articleId].
   */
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
  /** How many pages there are, when known: a page read from the cache does not say. */
  val totalPages: Int? = null,
) {
  val isLast: Boolean get() = items.isEmpty() || (totalPages != null && pageNo >= totalPages)
}

/** Which feed page to load, for which days and which section; null means no limit. */
data class FeedQuery(
  val pageNo: Int,
  val from: LocalDate? = null,
  val to: LocalDate? = null,
  val sectionId: String? = null,
  val pageSize: Int = DEFAULT_PAGE_SIZE,
) {
  companion object {
    const val DEFAULT_PAGE_SIZE = 20
  }
}
