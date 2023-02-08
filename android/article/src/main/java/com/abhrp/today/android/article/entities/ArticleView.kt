package com.abhrp.today.android.article.entities

import android.text.Spanned
import kotlinx.datetime.Instant

data class ArticleView(
  val headerImageUrl: String,
  val headline: String,
  val subtitle: String,
  val byline: String,
  val publishedDateTime: String,
  val lastModifiedDateTime: Instant,
  val body: String,
  val sectionName: String,
)
