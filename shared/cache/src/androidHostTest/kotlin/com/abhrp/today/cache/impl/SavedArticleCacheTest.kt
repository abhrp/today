package com.abhrp.today.cache.impl

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.abhrp.today.cache.Database
import com.abhrp.today.cache.TodayDatabase
import com.abhrp.today.cache.impl.article.ArticleCacheImpl
import com.abhrp.today.cache.impl.saved_article.SavedArticleCacheImpl
import com.abhrp.today.domain.model.Article
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

class SavedArticleCacheTest {

  private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { TodayDatabase.Schema.create(it) }
  private val database = Database(driver)
  private val articles = ArticleCacheImpl(database)
  private val saved = SavedArticleCacheImpl(database)

  @AfterTest
  fun tearDown() = driver.close()

  private fun article(id: String) = Article(
    id = id,
    type = "article",
    title = "Title $id",
    body = "<p>body</p>",
    bodyText = "body",
    publishedAt = Instant.parse("2026-12-20T10:00:00Z"),
    lastModified = Instant.parse("2026-12-20T11:00:00Z"),
    publication = "Publication",
    sectionName = "News",
    sectionId = "news",
  )

  @Test
  fun savedArticlesAreLookedUpByArticleIdNewestFirst() = runTest {
    articles.saveArticle(article("world/2026/dec/20/first"))
    articles.saveArticle(article("world/2026/dec/21/second"))

    saved.saveArticle("world/2026/dec/20/first")
    saved.saveArticle("world/2026/dec/21/second")

    assertEquals(
      listOf("world/2026/dec/21/second", "world/2026/dec/20/first"),
      saved.getSavedArticles().map { it.id },
    )
    assertTrue(saved.isSaved("world/2026/dec/20/first"))
  }

  @Test
  fun bookmarkWithoutCachedArticleIsSkipped() = runTest {
    saved.saveArticle("world/2026/dec/21/never-fetched")

    assertEquals(emptyList(), saved.getSavedArticles())
  }

  @Test
  fun unsavedArticleHasNoSavedStatus() = runTest {
    articles.saveArticle(article("world/2026/dec/21/story"))

    assertFalse(saved.isSaved("world/2026/dec/21/story"))
  }
}
