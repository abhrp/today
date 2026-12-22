package com.abhrp.today.domain.model

/** The front page of an edition: what its editors chose and what its readers open most. */
data class TopStories(
  val editorsPicks: List<NewsItem>,
  val mostViewed: List<NewsItem>,
)

/** The versions of the news site, each with its own front page. */
enum class Edition { UK, US, AU, EUROPE, INTERNATIONAL }
