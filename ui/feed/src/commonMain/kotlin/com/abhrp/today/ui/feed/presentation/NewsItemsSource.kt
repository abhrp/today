package com.abhrp.today.ui.feed.presentation

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.abhrp.today.ui.core.errors.DomainException
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetNewsUseCase
import kotlin.coroutines.cancellation.CancellationException

class NewsItemsSource(
  private val getNews: GetNewsUseCase,
) : PagingSource<Int, NewsItem>() {

  // The feed moves while it is read, so a story can come back on a later page. Paging creates a
  // new source for every refresh, so this only spans one pass through the feed.
  private val seenIds = mutableSetOf<String>()

  // Keys are page numbers, so map the anchor item position back to the page that contains it.
  override fun getRefreshKey(state: PagingState<Int, NewsItem>): Int? {
    val anchor = state.anchorPosition ?: return null
    val page = state.closestPageToPosition(anchor) ?: return null
    return page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
  }

  override suspend fun load(params: LoadParams<Int>): LoadResult<Int, NewsItem> {
    val pageNo = params.key ?: 1
    val result = try {
      getNews(pageNo)
    } catch (e: CancellationException) {
      // Must propagate so Paging can stop the load.
      throw e
    } catch (e: Exception) {
      // A bug or a local storage failure: show the error with Retry rather than crash.
      AppLogger.e("Feed page $pageNo failed", e)
      Outcome.Failure(DomainError.Unknown)
    }
    return when (result) {
      // Surface failures to the UI (retry) instead of ending the list silently.
      is Outcome.Failure -> LoadResult.Error(DomainException(result.error))
      is Outcome.Success -> {
        val page = result.value
        LoadResult.Page(
          data = page.items.filter { seenIds.add(it.itemId) },
          prevKey = if (pageNo == 1) null else pageNo - 1,
          nextKey = if (page.items.isEmpty()) null else page.pageNo + 1,
        )
      }
    }
  }
}
