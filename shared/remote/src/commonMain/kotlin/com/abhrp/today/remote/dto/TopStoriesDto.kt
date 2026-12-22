package com.abhrp.today.remote.dto

import com.abhrp.today.domain.model.TopStories
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class TopStoriesDto(
  @SerialName("editorsPicks") val editorsPicks: List<NewsItemDto>,
  @SerialName("mostViewed") val mostViewed: List<NewsItemDto>,
)

/** The related endpoint's JSON: a list without pages. */
@Serializable
internal data class StoriesDto(@SerialName("items") val items: List<NewsItemDto>)

internal fun TopStoriesDto.toDomain() = TopStories(
  editorsPicks = editorsPicks.toStories(),
  mostViewed = mostViewed.toStories(),
)

/** For lists shown whole: a story listed twice would give two rows the same key. */
internal fun List<NewsItemDto>.toStories() = map { it.toDomain() }.distinctBy { it.articleId }
