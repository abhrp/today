package com.abhrp.today.cache.impl

import kotlinx.coroutines.flow.first
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlPreparedStatement
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.abhrp.today.cache.Database
import com.abhrp.today.cache.TodayDatabase
import com.abhrp.today.cache.impl.article.ArticleCacheImpl
import com.abhrp.today.cache.impl.feed.NewsCacheImpl
import com.abhrp.today.cache.impl.saved_article.SavedArticleCacheImpl
import com.abhrp.today.domain.model.NewsItem
import java.util.concurrent.Executors
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.runBlocking

/** Every SQL statement must run on the injected dispatcher, never on the caller's thread. */
class CacheDispatcherTest {

  private class ThreadRecordingDriver(private val delegate: SqlDriver) : SqlDriver by delegate {
    val threads = mutableSetOf<String>()

    override fun execute(
      identifier: Int?,
      sql: String,
      parameters: Int,
      binders: (SqlPreparedStatement.() -> Unit)?,
    ): QueryResult<Long> {
      threads += Thread.currentThread().name.substringBefore(" @")
      return delegate.execute(identifier, sql, parameters, binders)
    }

    override fun <R> executeQuery(
      identifier: Int?,
      sql: String,
      mapper: (SqlCursor) -> QueryResult<R>,
      parameters: Int,
      binders: (SqlPreparedStatement.() -> Unit)?,
    ): QueryResult<R> {
      threads += Thread.currentThread().name.substringBefore(" @")
      return delegate.executeQuery(identifier, sql, mapper, parameters, binders)
    }
  }

  private val executor = Executors.newSingleThreadExecutor { Thread(it, IO_THREAD) }
  private val io = executor.asCoroutineDispatcher()
  private val jdbc = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { TodayDatabase.Schema.create(it) }
  private val driver = ThreadRecordingDriver(jdbc)
  private val database = Database(driver)

  @AfterTest
  fun tearDown() {
    jdbc.close()
    executor.shutdown()
  }

  private val item = NewsItem(
    itemId = "1",
    articleId = "world/2026/dec/20/story",
    type = "article",
    title = "Title",
    url = "https://example.com/1",
    publishedAt = Instant.parse("2026-12-20T10:00:00Z"),
    imageUrl = "https://example.com/1.jpg",
    sectionName = "World",
  )

  @Test
  fun allCacheQueriesRunOnInjectedDispatcher() = runBlocking {
    val newsCache = NewsCacheImpl(database, io)
    val articleCache = ArticleCacheImpl(database, io)
    val savedCache = SavedArticleCacheImpl(database, io)

    newsCache.removeAllNewsItems()
    newsCache.saveAllNewsItem(listOf(item), pageNo = 1)
    assertEquals(1, newsCache.getNewsItems(1).size)
    assertEquals(item.articleId, articleCache.getNewsItem("1")?.articleId)
    articleCache.getArticle(item.articleId)
    savedCache.saveArticle(item.articleId, Instant.parse("2026-12-21T10:00:00Z"))
    savedCache.observeIsSaved(item.articleId).first()
    savedCache.observeSavedArticles().first()
    savedCache.removeArticle(item.articleId)

    assertTrue(driver.threads.isNotEmpty())
    assertEquals(setOf(IO_THREAD), driver.threads)
  }

  private companion object {
    const val IO_THREAD = "db-io"
  }
}
