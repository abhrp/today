package com.abhrp.today.data.repository

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.news_feed.NewsItem
import com.abhrp.today.common.entities.news_feed.NewsRequest
import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.data.store.feed.NewsCache
import com.abhrp.today.data.store.feed.NewsRemote
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

class NewsRepositoryImplTest {

  private fun item(itemId: String) = NewsItem(
    itemId = itemId,
    id = "world/2026/dec/21/$itemId",
    type = "article",
    title = "Title $itemId",
    url = "https://example.com/$itemId",
    date = Instant.parse("2026-12-21T10:00:00Z"),
    imageUrl = "https://example.com/$itemId.jpg",
    sectionName = "World",
  )

  private fun page(pageNo: Int, vararg ids: String) = NewsResponse(
    total = 100,
    pages = 5,
    pageSize = 20,
    currentPage = pageNo,
    newsItems = ids.map(::item),
  )

  private fun request(pageNo: Int) =
    NewsRequest(pageNo = pageNo, fromDate = "2026-12-16", toDate = "2026-12-21")

  private class FakeRemote : NewsRemote {
    val pages = mutableMapOf<Int, ResultState<NewsResponse>>()
    override suspend fun getNews(request: NewsRequest) =
      pages[request.pageNo] ?: ResultState.Error("offline")
  }

  private class FakeCache : NewsCache {
    val pages = mutableMapOf<Int, List<NewsItem>>()
    override suspend fun saveAllNewsItem(list: List<NewsItem>, pageNo: Int) {
      pages[pageNo] = list
    }
    override suspend fun getNewsItems(pageNo: Int) = pages[pageNo].orEmpty()
    override suspend fun removeAllNewsItems() = pages.clear()
  }

  private val remote = FakeRemote()
  private val cache = FakeCache()
  private val repository = NewsRepositoryImpl(remote, cache)

  @Test
  fun eachPageIsCachedUnderItsOwnNumber() = runTest {
    remote.pages[1] = ResultState.Success(page(1, "a", "b"))
    remote.pages[2] = ResultState.Success(page(2, "c"))

    repository.getNews(request(1))
    repository.getNews(request(2))

    // Before the fix every page was stored as page 1.
    assertEquals(listOf("a", "b"), cache.pages[1]?.map { it.itemId })
    assertEquals(listOf("c"), cache.pages[2]?.map { it.itemId })
  }

  @Test
  fun networkFailureServesCachedPage() = runTest {
    cache.pages[1] = listOf(item("a"), item("b"))

    val result = repository.getNews(request(1))

    assertIs<ResultState.Success<NewsResponse>>(result)
    assertEquals(listOf("a", "b"), result.data?.newsItems?.map { it.itemId })
    assertEquals(1, result.data?.currentPage)
  }

  @Test
  fun networkFailureWithoutCachedPageReturnsError() = runTest {
    val result = repository.getNews(request(2))

    assertIs<ResultState.Error<NewsResponse>>(result)
    assertEquals("offline", result.error)
  }

  @Test
  fun refreshingPageOneDropsOlderPages() = runTest {
    cache.pages[3] = listOf(item("old"))
    remote.pages[1] = ResultState.Success(page(1, "new"))

    repository.getNews(request(1))

    assertEquals(mapOf(1 to listOf("new")), cache.pages.mapValues { (_, v) -> v.map { it.itemId } })
  }
}
