package com.abhrp.today.cache.impl

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.abhrp.today.cache.Database
import com.abhrp.today.cache.TodayDatabase
import com.abhrp.today.cache.impl.search.RecentSearchCacheImpl
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class RecentSearchCacheTest {
  private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { TodayDatabase.Schema.create(it) }
  private val cache = RecentSearchCacheImpl(Database(driver))

  @AfterTest
  fun tearDown() = driver.close()

  private suspend fun add(text: String, second: Long) = cache.add(text, Instant.fromEpochSeconds(second), keep = 3)

  @Test
  fun repeatedSearchMovesToTheFrontWhateverItsCase() = runTest {
    add("climate", 1)
    add("football", 2)
    add("Climate", 3)

    assertEquals(listOf("Climate", "football"), cache.observe().first())
  }

  @Test
  fun onlyTheLatestAreKept() = runTest {
    listOf("one", "two", "three", "four").forEachIndexed { index, text -> add(text, index.toLong()) }

    assertEquals(listOf("four", "three", "two"), cache.observe().first())
  }

  @Test
  fun clearRemovesAll() = runTest {
    add("climate", 1)
    cache.clear()

    assertEquals(emptyList(), cache.observe().first())
  }
}
