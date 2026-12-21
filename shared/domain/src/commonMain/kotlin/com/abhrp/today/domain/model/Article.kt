package com.abhrp.today.domain.model

import kotlin.time.Instant

/** A full article. [body] is HTML; [bodyText] is the same content as plain text. */
data class Article(
  val id: String,
  val type: String,
  val title: String,
  val subtitle: String = "",
  val byline: String = "",
  val body: String,
  val bodyText: String,
  val publishedAt: Instant,
  val lastModified: Instant,
  val imageUrl: String = "",
  val publication: String,
  val sectionName: String,
  val sectionId: String,
)
