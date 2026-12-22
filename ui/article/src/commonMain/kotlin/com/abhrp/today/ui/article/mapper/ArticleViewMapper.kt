package com.abhrp.today.ui.article.mapper

import com.abhrp.today.ui.article.entities.ArticleView
import com.abhrp.today.common.utils.AppDateFormatter
import com.abhrp.today.domain.model.Article
import com.abhrp.today.ui.article.html.parseArticleHtml

internal fun Article.toArticleView() = ArticleView(
  headerImageUrl = imageUrl,
  headline = title,
  subtitle = subtitle,
  byline = byline,
  publishedDateTime = AppDateFormatter.getFormattedDateTime(publishedAt),
  lastModifiedDateTime = lastModified,
  body = parseArticleHtml(body),
  sectionName = sectionName,
)
