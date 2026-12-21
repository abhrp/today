package com.abhrp.today.android.feed.presentation

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingSource.LoadResult
import androidx.paging.PagingState
import com.abhrp.today.android.core.errors.DomainException
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.repository.NewsRepository
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetNewsUseCase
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

  private fun item(index: Int) = NewsItem(
    itemId = "item-$index",
    articleId = "id-$index",
    type = "article",
    title = "Title $index",
    url = "https://example.com/$index",
    publishedAt = Instant.parse("2026-12-20T10:00:00Z"),
    imageUrl = "",
    sectionName = "News",
  )

  /** GetNewsUseCase over a repository that answers every query with [answer]. */
  private fun getNews(answer: (FeedQuery) -> Outcome<FeedPage>) = GetNewsUseCase(
    object : NewsRepository {
      override suspend fun getFeed(query: FeedQuery) = answer(query)
    }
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

  private val source = NewsItemsSource(getNews { error("not used") })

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

  private suspend fun load(result: Outcome<FeedPage>, key: Int? = null) =
    NewsItemsSource(getNews { result }).load(
      PagingSource.LoadParams.Refresh(key = key, loadSize = pageSize, placeholdersEnabled = false)
    )

  @Test
  fun failureIsLoadErrorCarryingTheDomainError() = runTest {
    val result = load(Outcome.Failure(DomainError.Network))

    assertTrue(result is LoadResult.Error)
    assertEquals(DomainError.Network, ((result as LoadResult.Error).throwable as DomainException).error)
  }

  @Test
  fun successfulPageLinksToNeighbours() = runTest {
    val result = load(Outcome.Success(FeedPage(pageNo = 2, items = listOf(item(1)))), key = 2)

    val page = result as LoadResult.Page
    assertEquals(1, page.prevKey)
    assertEquals(3, page.nextKey)
  }

  @Test
  fun unexpectedExceptionIsLoadErrorNotCrash() = runTest {
    val result = NewsItemsSource(getNews { throw IllegalStateException("disk full") }).load(
      PagingSource.LoadParams.Refresh(key = null, loadSize = pageSize, placeholdersEnabled = false)
    )

    assertEquals(DomainError.Unknown, ((result as LoadResult.Error).throwable as DomainException).error)
  }

  @Test
  fun cancellationPropagatesInsteadOfBecomingLoadError() {
    val cancelling = NewsItemsSource(getNews { throw CancellationException("scope cancelled") })

    assertThrows(CancellationException::class.java) {
      runBlocking {
        cancelling.load(PagingSource.LoadParams.Refresh(key = null, loadSize = pageSize, placeholdersEnabled = false))
      }
    }
  }

  @Test
  fun emptyPageEndsTheList() = runTest {
    val result = load(Outcome.Success(FeedPage(pageNo = 4, items = emptyList())), key = 4)

    assertNull((result as LoadResult.Page).nextKey)
  }
}
