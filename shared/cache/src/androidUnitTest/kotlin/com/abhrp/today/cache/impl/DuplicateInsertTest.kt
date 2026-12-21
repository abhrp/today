package com.abhrp.today.cache.impl

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.abhrp.today.cache.Database
import com.abhrp.today.cache.TodayDatabase
import com.abhrp.today.cache.impl.article.ArticleCacheImpl
import com.abhrp.today.cache.impl.feed.NewsCacheImpl
import com.abhrp.today.cache.impl.saved_article.SavedArticleCacheImpl
import com.abhrp.today.common.entities.aritcle.ArticleResponse
import com.abhrp.today.common.entities.news_feed.NewsItem
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

class DuplicateInsertTest {

  private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { TodayDatabase.Schema.create(it) }
  private val database = Database(driver)

  @AfterTest
  fun tearDown() = driver.close()

  private fun newsItem(itemId: String, title: String = "Title $itemId") = NewsItem(
    itemId = itemId,
    id = "section/2026/dec/20/$itemId",
    type = "article",
    title = title,
    url = "https://example.com/$itemId",
    date = Instant.parse("2026-12-20T10:00:00Z"),
    imageUrl = "https://example.com/$itemId.jpg",
    sectionName = "News",
  )

  private fun article(id: String, title: String) = ArticleResponse(
    id = id,
    type = "article",
    title = title,
    body = "<p>body</p>",
    bodyText = "body",
    date = Instant.parse("2026-12-20T10:00:00Z"),
    lastModified = Instant.parse("2026-12-20T11:00:00Z"),
    publication = "Publication",
    sectionName = "News",
    sectionId = "news",
  )

  @Test
  fun overlappingFeedPagesDoNotThrowAndKeepLatestCopy() = runTest {
    val cache = NewsCacheImpl(database)

    cache.saveAllNewsItem(listOf(newsItem("a"), newsItem("b")), pageNo = 1)
    // Page 2 repeats "b" because new stories shifted the offset.
    cache.saveAllNewsItem(listOf(newsItem("b", title = "Updated"), newsItem("c")), pageNo = 2)

    // The latest copy wins and belongs to the page it was last seen on.
    assertEquals(listOf("a"), cache.getNewsItems(1).map { it.itemId })
    val page2 = cache.getNewsItems(2)
    assertEquals(listOf("b", "c"), page2.map { it.itemId })
    assertEquals("Updated", page2.first().title)
  }

  @Test
  fun savingSameArticleTwiceReplacesIt() = runTest {
    val cache = ArticleCacheImpl(database)

    cache.saveArticle(article("x", "First"))
    cache.saveArticle(article("x", "Second"))

    assertEquals("Second", cache.getArticle("x")?.title)
  }

  @Test
  fun bookmarkingTwiceIsIdempotent() = runTest {
    val cache = SavedArticleCacheImpl(database)
    ArticleCacheImpl(database).saveArticle(article("x", "Title"))

    cache.saveArticle("x")
    cache.saveArticle("x")

    assertEquals("x", cache.getSavedArticle("x"))
    assertEquals(1, cache.getAllSavedArticles().size)
  }

  @Test
  fun feedItemsAreStoredUnderTheirPageInServerOrder() = runTest {
    val cache = NewsCacheImpl(database)

    cache.saveAllNewsItem(listOf(newsItem("z"), newsItem("a"), newsItem("m")), pageNo = 1)
    cache.saveAllNewsItem(listOf(newsItem("q")), pageNo = 2)

    assertEquals(listOf("z", "a", "m"), cache.getNewsItems(1).map { it.itemId })
    assertEquals(listOf("q"), cache.getNewsItems(2).map { it.itemId })
    assertEquals(emptyList(), cache.getNewsItems(3))
  }
}
