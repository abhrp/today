package com.abhrp.today.ui.stories

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.ui.core.errors.DomainException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow

/**
 * Any list of stories that comes in numbered pages. The next page is requested a few rows before
 * the end, not a whole page ahead: the API allows a limited number of requests a day.
 */
fun pagedStories(loadPage: suspend (pageNo: Int) -> Outcome<FeedPage>): Flow<PagingData<NewsItem>> =
  Pager(PagingConfig(pageSize = FeedQuery.DEFAULT_PAGE_SIZE, prefetchDistance = PREFETCH_DISTANCE)) {
    StoriesSource(loadPage)
  }.flow

private const val PREFETCH_DISTANCE = 5

internal class StoriesSource(
  private val loadPage: suspend (pageNo: Int) -> Outcome<FeedPage>,
) : PagingSource<Int, NewsItem>() {

  // The feed moves while it is read, so a story can come back on a later page. Compared by article:
  // the server gives every entry of every response a new itemId. Paging creates a new source for
  // each refresh, so this only spans one pass through the feed.
  private val seenArticles = mutableSetOf<String>()

  // Keys are page numbers, so map the anchor item position back to the page that contains it.
  override fun getRefreshKey(state: PagingState<Int, NewsItem>): Int? {
    val anchor = state.anchorPosition ?: return null
    val page = state.closestPageToPosition(anchor) ?: return null
    return page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
  }

  override suspend fun load(params: LoadParams<Int>): LoadResult<Int, NewsItem> {
    val pageNo = params.key ?: 1
    val result = try {
      loadPage(pageNo)
    } catch (e: CancellationException) {
      // Must propagate so Paging can stop the load.
      throw e
    } catch (e: Exception) {
      // A bug or a local storage failure: show the error with Retry rather than crash.
      AppLogger.e("Stories page $pageNo failed", e)
      Outcome.Failure(DomainError.Unknown)
    }
    return when (result) {
      // Surface failures to the UI (retry) instead of ending the list silently.
      is Outcome.Failure -> LoadResult.Error(DomainException(result.error))
      is Outcome.Success -> {
        val page = result.value
        LoadResult.Page(
          data = page.items.filter { seenArticles.add(it.articleId) },
          prevKey = if (pageNo == 1) null else pageNo - 1,
          nextKey = if (page.isLast) null else page.pageNo + 1,
        )
      }
    }
  }
}
