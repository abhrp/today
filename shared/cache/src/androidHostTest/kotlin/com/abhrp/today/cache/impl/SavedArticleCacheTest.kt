package com.abhrp.today.cache.impl

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.abhrp.today.cache.Database
import com.abhrp.today.cache.TodayDatabase
import com.abhrp.today.cache.impl.article.ArticleCacheImpl
import com.abhrp.today.cache.impl.saved_article.SavedArticleCacheImpl
import com.abhrp.today.domain.model.Article
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

class SavedArticleCacheTest {

  private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { TodayDatabase.Schema.create(it) }
  private val database = Database(driver)
  private val articles = ArticleCacheImpl(database)

  @AfterTest
  fun tearDown() = driver.close()

  private fun TestScope.savedCache(db: Database = database) =
    SavedArticleCacheImpl(db, UnconfinedTestDispatcher(testScheduler))

  private fun article(id: String, title: String = "Title $id") = Article(
    id = id,
    type = "article",
    title = title,
    body = "<p>body</p>",
    bodyText = "body",
    publishedAt = Instant.parse("2026-12-20T10:00:00Z"),
    lastModified = Instant.parse("2026-12-20T11:00:00Z"),
    publication = "Publication",
    sectionName = "News",
    sectionId = "news",
  )

  private val earlier = Instant.parse("2026-12-21T09:00:00Z")
  private val later = Instant.parse("2026-12-21T10:00:00Z")

  @Test
  fun savedArticlesAreListedNewestSaveFirst() = runTest {
    val saved = savedCache()
    articles.saveArticle(article("world/2026/dec/21/newer-story"))
    articles.saveArticle(article("world/2026/dec/20/older-story"))

    // Saved in the opposite order to publication: the list follows save time.
    saved.saveArticle("world/2026/dec/21/newer-story", earlier)
    saved.saveArticle("world/2026/dec/20/older-story", later)

    val list = saved.observeSavedArticles().first()
    assertEquals(listOf("world/2026/dec/20/older-story", "world/2026/dec/21/newer-story"), list.map { it.article.id })
    assertEquals(listOf(later, earlier), list.map { it.savedAt })
  }

  @Test
  fun savingTwiceKeepsTheFirstSaveTime() = runTest {
    val saved = savedCache()
    articles.saveArticle(article("world/2026/dec/21/story"))

    saved.saveArticle("world/2026/dec/21/story", earlier)
    saved.saveArticle("world/2026/dec/21/story", later)

    assertEquals(listOf(earlier), saved.observeSavedArticles().first().map { it.savedAt })
  }

  @Test
  fun bookmarkWithoutCachedArticleIsSkipped() = runTest {
    val saved = savedCache()
    saved.saveArticle("world/2026/dec/21/never-fetched", earlier)

    assertEquals(emptyList(), saved.observeSavedArticles().first())
  }

  @Test
  fun listUpdatesWhenArticlesAreSavedAndRemoved() = runTest {
    val saved = savedCache()
    articles.saveArticle(article("world/2026/dec/21/story"))
    val emissions = mutableListOf<List<String>>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      saved.observeSavedArticles().collect { list -> emissions += list.map { it.article.id } }
    }
    runCurrent()

    saved.saveArticle("world/2026/dec/21/story", earlier)
    runCurrent()
    saved.removeArticle("world/2026/dec/21/story")
    runCurrent()

    assertEquals(listOf(emptyList(), listOf("world/2026/dec/21/story"), emptyList()), emissions)
  }

  @Test
  fun refreshingTheArticleKeepsItSavedWithNewContent() = runTest {
    val saved = savedCache()
    articles.saveArticle(article("world/2026/dec/21/live", title = "Live: first"))
    saved.saveArticle("world/2026/dec/21/live", earlier)

    // A later fetch replaces the cached Article row (INSERT OR REPLACE).
    articles.saveArticle(article("world/2026/dec/21/live", title = "Live: updated"))

    assertEquals(listOf("Live: updated"), saved.observeSavedArticles().first().map { it.article.title })
  }

  @Test
  fun isSavedFollowsSaveAndRemove() = runTest {
    val saved = savedCache()
    articles.saveArticle(article("world/2026/dec/21/story"))
    val states = mutableListOf<Boolean>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      saved.observeIsSaved("world/2026/dec/21/story").toList(states)
    }
    runCurrent()

    saved.saveArticle("world/2026/dec/21/story", earlier)
    runCurrent()
    saved.saveArticle("world/2026/dec/21/story", later) // no change, no emission
    runCurrent()
    saved.removeArticle("world/2026/dec/21/story")
    runCurrent()

    assertEquals(listOf(false, true, false), states)
  }

  @Test
  fun migrationFromVersion1KeepsExistingBookmarks() = runTest {
    // The schema as released in version 1 (no savedAt), snapshotted by generateSqlDelightSchema.
    val v1 = File.createTempFile("today-v1", ".db").apply { deleteOnExit() }
    File("src/commonMain/sqldelight/databases/1.db").copyTo(v1, overwrite = true)
    val oldDriver = JdbcSqliteDriver("jdbc:sqlite:${v1.absolutePath}")
    try {
      val oldDatabase = Database(oldDriver)
      ArticleCacheImpl(oldDatabase).saveArticle(article("world/2026/dec/01/old"))
      oldDriver.execute(null, "INSERT INTO SAVEDARTICLE(id) VALUES ('world/2026/dec/01/old')", 0)

      TodayDatabase.Schema.migrate(oldDriver, 1, TodayDatabase.Schema.version)

      val saved = savedCache(oldDatabase)
      saved.saveArticle("world/2026/dec/21/new", later)
      ArticleCacheImpl(oldDatabase).saveArticle(article("world/2026/dec/21/new"))
      val list = saved.observeSavedArticles().first()
      // Pre-migration bookmarks get savedAt 0 and sort after anything saved since.
      assertEquals(listOf("world/2026/dec/21/new", "world/2026/dec/01/old"), list.map { it.article.id })
      assertEquals(Instant.fromEpochMilliseconds(0), list.last().savedAt)
    } finally {
      oldDriver.close()
    }
  }
}
