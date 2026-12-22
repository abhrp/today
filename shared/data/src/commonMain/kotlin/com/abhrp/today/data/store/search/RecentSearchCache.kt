package com.abhrp.today.data.store.search

import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

interface RecentSearchCache {
  /** Latest first. */
  fun observe(): Flow<List<String>>

  /** Adds [text], or moves it to the front, and drops all but the latest [keep]. */
  suspend fun add(text: String, searchedAt: Instant, keep: Int)

  suspend fun clear()
}
