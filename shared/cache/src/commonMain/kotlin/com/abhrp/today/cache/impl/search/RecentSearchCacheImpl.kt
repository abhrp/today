package com.abhrp.today.cache.impl.search

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.abhrp.today.cache.Database
import com.abhrp.today.data.store.search.RecentSearchCache
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class RecentSearchCacheImpl(
  database: Database,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : RecentSearchCache {
  private val query = database.dbQuery

  override fun observe(): Flow<List<String>> = query.selectRecentSearches().asFlow().mapToList(ioDispatcher)

  override suspend fun add(text: String, searchedAt: Instant, keep: Int): Unit = withContext(ioDispatcher) {
    query.transaction {
      query.insertRecentSearch(text, searchedAt.toEpochMilliseconds())
      query.keepLatestRecentSearches(keep.toLong())
    }
  }

  override suspend fun clear() {
    withContext(ioDispatcher) { query.removeAllRecentSearches() }
  }
}
