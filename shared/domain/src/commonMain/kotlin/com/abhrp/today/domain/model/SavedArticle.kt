package com.abhrp.today.domain.model

import kotlin.time.Instant

/** An article the user bookmarked, and when. */
data class SavedArticle(
  val article: Article,
  val savedAt: Instant,
)
