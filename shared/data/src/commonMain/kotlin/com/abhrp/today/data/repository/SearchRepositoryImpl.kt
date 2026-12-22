package com.abhrp.today.data.repository

import com.abhrp.today.data.store.search.RecentSearchCache
import com.abhrp.today.data.store.search.SearchRemote
import com.abhrp.today.domain.model.SearchRequest
import com.abhrp.today.domain.repository.SearchRepository
import kotlin.time.Instant

/** Results are not cached. What was searched for stays on the device. */
class SearchRepositoryImpl(
  private val searchRemote: SearchRemote,
  private val recentSearchCache: RecentSearchCache,
) : SearchRepository {
  override suspend fun search(request: SearchRequest, pageNo: Int) = searchRemote.search(request, pageNo)

  override fun observeRecentSearches() = recentSearchCache.observe()

  override suspend fun addRecentSearch(text: String, searchedAt: Instant) =
    recentSearchCache.add(text, searchedAt, keep = RECENT_SEARCHES)

  override suspend fun clearRecentSearches() = recentSearchCache.clear()

  private companion object {
    const val RECENT_SEARCHES = 10
  }
}
