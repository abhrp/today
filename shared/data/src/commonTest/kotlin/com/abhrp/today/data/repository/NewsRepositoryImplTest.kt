package com.abhrp.today.data.repository

import com.abhrp.today.data.store.feed.NewsCache
import com.abhrp.today.data.store.feed.NewsRemote
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class NewsRepositoryImplTest {
  private fun item(itemId: String) = NewsItem(
    itemId = itemId,
    articleId = "world/2026/dec/21/$itemId",
    type = "article",
    title = "Title $itemId",
    url = "https://example.com/$itemId",
    publishedAt = Instant.parse("2026-12-21T10:00:00Z"),
    imageUrl = "https://example.com/$itemId.jpg",
    sectionName = "World",
  )

  private fun page(pageNo: Int, vararg ids: String) = FeedPage(pageNo = pageNo, items = ids.map(::item))

  private fun query(pageNo: Int) =
    FeedQuery(pageNo = pageNo, from = LocalDate(2026, 12, 16), to = LocalDate(2026, 12, 21))

  private class FakeRemote : NewsRemote {
    val pages = mutableMapOf<Int, Outcome<FeedPage>>()

    override suspend fun getFeed(query: FeedQuery) =
      pages[query.pageNo] ?: Outcome.Failure(DomainError.Network)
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
    remote.pages[1] = Outcome.Success(page(1, "a", "b"))
    remote.pages[2] = Outcome.Success(page(2, "c"))

    repository.getFeed(query(1))
    repository.getFeed(query(2))

    // Before the fix every page was stored as page 1.
    assertEquals(listOf("a", "b"), cache.pages[1]?.map { it.itemId })
    assertEquals(listOf("c"), cache.pages[2]?.map { it.itemId })
  }

  @Test
  fun networkFailureServesCachedPage() = runTest {
    cache.pages[1] = listOf(item("a"), item("b"))

    val page = assertIs<Outcome.Success<FeedPage>>(repository.getFeed(query(1))).value

    assertEquals(listOf("a", "b"), page.items.map { it.itemId })
    assertEquals(1, page.pageNo)
  }

  @Test
  fun networkFailureWithoutCachedPageKeepsTheError() = runTest {
    assertEquals(Outcome.Failure(DomainError.Network), repository.getFeed(query(2)))
  }

  @Test
  fun refreshingPageOneDropsOlderPages() = runTest {
    cache.pages[3] = listOf(item("old"))
    remote.pages[1] = Outcome.Success(page(1, "new"))

    repository.getFeed(query(1))

    assertEquals(mapOf(1 to listOf("new")), cache.pages.mapValues { (_, v) -> v.map { it.itemId } })
  }

  @Test
  fun sectionNeitherReplacesNorReadsTheCachedFeed() = runTest {
    cache.pages[1] = listOf(item("all"))
    val section = FeedQuery(pageNo = 1, sectionId = "science")

    assertEquals(Outcome.Failure(DomainError.Network), repository.getFeed(section))
    remote.pages[1] = Outcome.Success(page(1, "science"))
    assertEquals(remote.pages[1], repository.getFeed(section))

    assertEquals(listOf("all"), cache.pages[1]?.map { it.itemId })
  }
}
