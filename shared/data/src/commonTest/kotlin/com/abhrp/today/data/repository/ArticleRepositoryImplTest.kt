package com.abhrp.today.data.repository

import com.abhrp.today.data.store.article.ArticleCache
import com.abhrp.today.data.store.article.ArticleRemote
import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

class ArticleRepositoryImplTest {
  private fun article(title: String) = Article(
    id = ID,
    type = "liveblog",
    title = title,
    body = "<p>body</p>",
    bodyText = "body",
    publishedAt = Instant.parse("2026-12-20T10:00:00Z"),
    lastModified = Instant.parse("2026-12-20T11:00:00Z"),
    publication = "Publication",
    sectionName = "News",
    sectionId = "news",
  )

  private class FakeRemote(var result: Outcome<Article>) : ArticleRemote {
    var calls = 0

    override suspend fun getArticle(id: String): Outcome<Article> {
      calls++
      return result
    }

    override suspend fun getRelatedStories(id: String) = error("not used")
  }

  private class FakeCache : ArticleCache {
    val articles = mutableMapOf<String, Article>()

    override suspend fun getNewsItem(itemId: String): NewsItem? = null

    override suspend fun saveArticle(article: Article) {
      articles[article.id] = article
    }

    override suspend fun getArticle(id: String) = articles[id]
  }

  private val cache = FakeCache()

  @Test
  fun cachedArticleIsRefreshedFromRemote() = runTest {
    cache.articles[ID] = article("Old headline")
    val remote = FakeRemote(Outcome.Success(article("Updated headline")))

    val result = ArticleRepositoryImpl(remote, cache).getArticle(ID)

    // Before the fix the cached copy was returned and the remote never called.
    assertEquals(1, remote.calls)
    assertEquals("Updated headline", assertIs<Outcome.Success<Article>>(result).value.title)
    assertEquals("Updated headline", cache.articles[ID]?.title)
  }

  @Test
  fun remoteFailureFallsBackToCache() = runTest {
    cache.articles[ID] = article("Cached headline")
    val remote = FakeRemote(Outcome.Failure(DomainError.Network))

    val result = ArticleRepositoryImpl(remote, cache).getArticle(ID)

    assertEquals("Cached headline", assertIs<Outcome.Success<Article>>(result).value.title)
  }

  @Test
  fun remoteFailureWithoutCacheKeepsTheError() = runTest {
    val remote = FakeRemote(Outcome.Failure(DomainError.Network))

    val result = ArticleRepositoryImpl(remote, cache).getArticle(ID)

    assertEquals(Outcome.Failure(DomainError.Network), result)
  }

  private companion object {
    const val ID = "uk-news/live/2026/dec/21/story"
  }
}
