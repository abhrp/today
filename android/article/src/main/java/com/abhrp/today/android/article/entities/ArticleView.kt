package com.abhrp.today.android.article.entities

import android.text.Spanned
import kotlinx.datetime.Instant

data class ArticleView(
  val headerImageUrl: String,
  val headline: String,
  val subtitle: Spanned,
  val byline: String,
  val publishedDateTime: String,
  val lastModifiedDateTime: Instant,
  val body: Spanned,
  val sectionName: String,
)
