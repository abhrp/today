package com.abhrp.today.ui.article.entities

import com.abhrp.today.ui.article.html.BodyBlock
import kotlin.time.Instant

internal data class ArticleView(
  val headerImageUrl: String,
  val headline: String,
  val subtitle: String,
  val byline: String,
  val publishedDateTime: String,
  val lastModifiedDateTime: Instant,
  val body: List<BodyBlock>,
  val sectionName: String,
)
