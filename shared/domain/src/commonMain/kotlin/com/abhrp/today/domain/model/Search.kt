package com.abhrp.today.domain.model

enum class StoryOrder { RELEVANCE, NEWEST, OLDEST }

/** What to search for. [text] is trimmed and at least [MIN_LENGTH] long; [of] makes sure of it. */
data class SearchRequest(
  val text: String,
  val order: StoryOrder = StoryOrder.RELEVANCE,
  /** Only stories of this section; null searches all of them. */
  val sectionId: String? = null,
) {
  companion object {
    /** The server rejects anything shorter. */
    const val MIN_LENGTH = 3

    /** Null when [text] is too short to search for. */
    fun of(text: String, order: StoryOrder = StoryOrder.RELEVANCE, sectionId: String? = null): SearchRequest? =
      text.trim().takeIf { it.length >= MIN_LENGTH }?.let { SearchRequest(it, order, sectionId) }
  }
}
