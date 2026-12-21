package com.abhrp.today.data.repository

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse
import com.abhrp.today.common.entities.news_feed.NewsItem
import com.abhrp.today.data.store.article.ArticleCache
import com.abhrp.today.data.store.article.ArticleRemote
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

class ArticleRepositoryImplTest {

  private fun article(title: String) = ArticleResponse(
    id = ID,
    type = "liveblog",
    title = title,
    body = "<p>body</p>",
    bodyText = "body",
    date = Instant.parse("2026-12-20T10:00:00Z"),
    lastModified = Instant.parse("2026-12-20T11:00:00Z"),
    publication = "Publication",
    sectionName = "News",
    sectionId = "news",
  )

  private class FakeRemote(var result: ResultState<ArticleResponse>) : ArticleRemote {
    var calls = 0
    override suspend fun getArticle(id: String): ResultState<ArticleResponse> {
      calls++
      return result
    }
  }

  private class FakeCache : ArticleCache {
    val articles = mutableMapOf<String, ArticleResponse>()
    override suspend fun getNewsItem(itemId: String): NewsItem? = null
    override suspend fun saveArticle(articleResponse: ArticleResponse) {
      articles[articleResponse.id] = articleResponse
    }
    override suspend fun getArticle(id: String) = articles[id]
    override suspend fun saveArticleOnDevice(itemId: String) = Unit
    override suspend fun getAllSavedArticles(): List<ArticleResponse> = emptyList()
    override suspend fun getSavedArticle(itemId: String): String? = null
  }

  private val cache = FakeCache()

  @Test
  fun cachedArticleIsRefreshedFromRemote() = runTest {
    cache.articles[ID] = article("Old headline")
    val remote = FakeRemote(ResultState.Success(article("Updated headline")))

    val result = ArticleRepositoryImpl(remote, cache).getArticle(ID)

    // Before the fix the cached copy was returned and the remote never called.
    assertEquals(1, remote.calls)
    assertEquals("Updated headline", result.data?.title)
    assertEquals("Updated headline", cache.articles[ID]?.title)
  }

  @Test
  fun remoteFailureFallsBackToCache() = runTest {
    cache.articles[ID] = article("Cached headline")
    val remote = FakeRemote(ResultState.Error("offline"))

    val result = ArticleRepositoryImpl(remote, cache).getArticle(ID)

    assertIs<ResultState.Success<ArticleResponse>>(result)
    assertEquals("Cached headline", result.data?.title)
  }

  @Test
  fun remoteFailureWithoutCacheReturnsError() = runTest {
    val remote = FakeRemote(ResultState.Error("offline"))

    val result = ArticleRepositoryImpl(remote, cache).getArticle(ID)

    assertIs<ResultState.Error<ArticleResponse>>(result)
    assertEquals("offline", result.error)
  }

  private companion object {
    const val ID = "uk-news/live/2026/dec/21/story"
  }
}
