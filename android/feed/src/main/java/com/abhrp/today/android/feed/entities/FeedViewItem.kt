package com.abhrp.today.android.feed.entities

import kotlinx.datetime.Instant

data class FeedViewItem(
  val id: String,
  val type: String,
  val title: String,
  val url: String,
  val date: Instant,
  val imageUrl: String,
  val sectionName: String,
)
