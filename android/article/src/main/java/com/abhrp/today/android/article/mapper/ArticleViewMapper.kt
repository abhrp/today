package com.abhrp.today.android.article.mapper

import com.abhrp.today.android.article.entities.ArticleView
import com.abhrp.today.common.utils.AppDateFormatter
import com.abhrp.today.domain.model.Article

internal fun Article.toArticleView() = ArticleView(
  headerImageUrl = imageUrl,
  headline = title,
  subtitle = subtitle,
  byline = byline,
  publishedDateTime = AppDateFormatter.getFormattedDateTime(publishedAt),
  lastModifiedDateTime = lastModified,
  body = body,
  sectionName = sectionName,
)
