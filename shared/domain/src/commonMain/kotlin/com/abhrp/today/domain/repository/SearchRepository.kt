package com.abhrp.today.domain.repository

import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.SearchRequest
import com.abhrp.today.domain.result.Outcome
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

interface SearchRepository {
  suspend fun search(request: SearchRequest, pageNo: Int): Outcome<FeedPage>

  /** Texts searched for on this device, latest first. */
  fun observeRecentSearches(): Flow<List<String>>

  suspend fun addRecentSearch(text: String, searchedAt: Instant)

  suspend fun clearRecentSearches()
}
