package com.abhrp.today.android.feed.presentation

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingSource.LoadResult
import androidx.paging.PagingState
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.news_feed.NewsItem
import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Instant
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class NewsItemsSourceTest {

  private val pageSize = 20

  private object UnusedInteractor : GetNewsInteractor {
    override suspend fun execute(pageNo: Int): ResultState<NewsResponse> = error("not used")
  }

  private fun item(index: Int) = NewsItem(
    itemId = "item-$index",
    id = "id-$index",
    type = "article",
    title = "Title $index",
    url = "https://example.com/$index",
    date = Instant.parse("2026-12-20T10:00:00Z"),
    imageUrl = "",
    sectionName = "News",
  )

  private fun page(pageNo: Int, lastPage: Int) = LoadResult.Page(
    data = (0 until pageSize).map { item((pageNo - 1) * pageSize + it) },
    prevKey = if (pageNo == 1) null else pageNo - 1,
    nextKey = if (pageNo == lastPage) null else pageNo + 1,
  )

  private fun state(anchorPosition: Int?, vararg pageNos: Int) = PagingState(
    pages = pageNos.map { page(it, lastPage = pageNos.last()) },
    anchorPosition = anchorPosition,
    config = PagingConfig(pageSize = pageSize),
    leadingPlaceholderCount = 0,
  )

  private val source = NewsItemsSource(UnusedInteractor)

  @Test
  fun refreshKeyIsPageContainingAnchorNotItemIndex() {
    // Item 37 lives on page 2 (items 20..39); returning 37 would load page 37.
    assertEquals(2, source.getRefreshKey(state(anchorPosition = 37, 1, 2, 3)))
  }

  @Test
  fun refreshKeyForFirstPageUsesNextKey() {
    assertEquals(1, source.getRefreshKey(state(anchorPosition = 5, 1, 2)))
  }

  @Test
  fun refreshKeyForOnlyPageWithNoNeighbours() {
    assertNull(source.getRefreshKey(state(anchorPosition = 5, 1)))
  }

  @Test
  fun refreshKeyWithoutAnchorIsNull() {
    assertNull(source.getRefreshKey(state(anchorPosition = null, 1, 2)))
  }

  private class StubInteractor(private val result: ResultState<NewsResponse>) : GetNewsInteractor {
    override suspend fun execute(pageNo: Int) = result
  }

  private fun response(currentPage: Int, items: List<NewsItem>) =
    NewsResponse(total = 100, pages = 5, pageSize = pageSize, currentPage = currentPage, newsItems = items)

  private suspend fun load(result: ResultState<NewsResponse>, key: Int? = null) =
    NewsItemsSource(StubInteractor(result)).load(
      PagingSource.LoadParams.Refresh(key = key, loadSize = pageSize, placeholdersEnabled = false)
    )

  @Test
  fun failedResponseIsLoadErrorNotEndOfList() = runTest {
    val result = load(ResultState.Error("Unable to resolve host"))

    assertTrue(result is LoadResult.Error)
    assertEquals("Unable to resolve host", (result as LoadResult.Error).throwable.message)
  }

  @Test
  fun successfulPageLinksToNeighbours() = runTest {
    val result = load(ResultState.Success(response(currentPage = 2, items = listOf(item(1)))), key = 2)

    val page = result as LoadResult.Page
    assertEquals(1, page.prevKey)
    assertEquals(3, page.nextKey)
  }

  @Test
  fun cancellationPropagatesInsteadOfBecomingLoadError() {
    val cancelling = object : GetNewsInteractor {
      override suspend fun execute(pageNo: Int): ResultState<NewsResponse> = throw CancellationException("scope cancelled")
    }

    assertThrows(CancellationException::class.java) {
      runBlocking {
        NewsItemsSource(cancelling).load(
          PagingSource.LoadParams.Refresh(key = null, loadSize = pageSize, placeholdersEnabled = false)
        )
      }
    }
  }

  @Test
  fun emptyPageEndsTheList() = runTest {
    val result = load(ResultState.Success(response(currentPage = 4, items = emptyList())), key = 4)

    assertNull((result as LoadResult.Page).nextKey)
  }
}
