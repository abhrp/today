package com.abhrp.today.cache.impl

import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.model.SavedArticle
import kotlin.time.Instant

// SQLDelight query mappers: one place that turns rows into domain models.

@Suppress("UNUSED_PARAMETER") // pageNo is a cache column, not part of the model.
internal fun newsItemRow(
  itemId: String,
  id: String,
  type: String,
  title: String,
  url: String,
  date: String,
  imageUrl: String,
  sectionName: String,
  pageNo: Long,
) = NewsItem(
  itemId = itemId,
  articleId = id,
  type = type,
  title = title,
  url = url,
  publishedAt = Instant.parse(date),
  imageUrl = imageUrl,
  sectionName = sectionName,
)

internal fun articleRow(
  id: String,
  type: String,
  title: String,
  subTitle: String,
  byline: String,
  body: String,
  bodyText: String,
  date: String,
  lastModified: String,
  imageUrl: String,
  publication: String,
  sectionName: String,
  sectionId: String,
) = Article(
  id = id,
  type = type,
  title = title,
  subtitle = subTitle,
  byline = byline,
  body = body,
  bodyText = bodyText,
  publishedAt = Instant.parse(date),
  lastModified = Instant.parse(lastModified),
  imageUrl = imageUrl,
  publication = publication,
  sectionName = sectionName,
  sectionId = sectionId,
)

internal fun savedArticleRow(
  id: String,
  type: String,
  title: String,
  subTitle: String,
  byline: String,
  body: String,
  bodyText: String,
  date: String,
  lastModified: String,
  imageUrl: String,
  publication: String,
  sectionName: String,
  sectionId: String,
  savedAt: Long,
) = SavedArticle(
  article = articleRow(
    id, type, title, subTitle, byline, body, bodyText, date, lastModified, imageUrl,
    publication, sectionName, sectionId,
  ),
  savedAt = Instant.fromEpochMilliseconds(savedAt),
)
