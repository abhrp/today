package com.abhrp.today.main.api

import com.abhrp.today.common.utils.AppDateFormatter
import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.model.SavedArticle

// Plain types for the iOS app: strings, numbers and lists only, so Swift needs no knowledge of
// the domain module. Instants are epoch milliseconds.

data class Headline(
  val itemId: String,
  val articleId: String,
  val title: String,
  val section: String,
  val imageUrl: String,
  val publishedAtMillis: Long,
)

/** One feed page. An empty page means there are no more. */
data class HeadlinePage(
  val pageNo: Int,
  val headlines: List<Headline>,
)

data class ArticleDetails(
  val id: String,
  val title: String,
  val byline: String,
  /** HTML from the API; render it, never evaluate scripts in it. */
  val bodyHtml: String,
  val section: String,
  val imageUrl: String,
  /** Formatted like Android's article header, e.g. "21 Dec 2026 1:09 PM". */
  val publishedDisplay: String,
  val lastModifiedMillis: Long,
)

data class SavedHeadline(
  val articleId: String,
  val title: String,
  val section: String,
  val imageUrl: String,
  /** 0 for bookmarks made before save times were recorded. */
  val savedAtMillis: Long,
)

internal fun NewsItem.toHeadline() = Headline(
  itemId = itemId,
  articleId = articleId,
  title = title,
  section = sectionName,
  imageUrl = imageUrl,
  publishedAtMillis = publishedAt.toEpochMilliseconds(),
)

internal fun Article.toDetails() = ArticleDetails(
  id = id,
  title = title,
  byline = byline,
  bodyHtml = body,
  section = sectionName,
  imageUrl = imageUrl,
  publishedDisplay = AppDateFormatter.getFormattedDateTime(publishedAt),
  lastModifiedMillis = lastModified.toEpochMilliseconds(),
)

internal fun SavedArticle.toSavedHeadline() = SavedHeadline(
  articleId = article.id,
  title = article.title,
  section = article.sectionName,
  imageUrl = article.imageUrl,
  savedAtMillis = savedAt.toEpochMilliseconds(),
)
