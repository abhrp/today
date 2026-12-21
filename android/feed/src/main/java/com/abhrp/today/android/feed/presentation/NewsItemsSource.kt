package com.abhrp.today.android.feed.presentation

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.abhrp.today.common.entities.news_feed.NewsItem
import com.abhrp.today.common.entities.ResultState.Success
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class NewsItemsSource(
  private val getNewsInteractor: GetNewsInteractor,
) : PagingSource<Int, NewsItem>() {

  // Keys are page numbers, so map the anchor item position back to the page that contains it.
  override fun getRefreshKey(state: PagingState<Int, NewsItem>): Int? {
    val anchor = state.anchorPosition ?: return null
    val page = state.closestPageToPosition(anchor) ?: return null
    return page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
  }

  override suspend fun load(params: LoadParams<Int>): LoadResult<Int, NewsItem> {
    return try {
      val nextPage = params.key ?: 1
      val response = getNewsInteractor.execute(pageNo = nextPage)
      if (response !is Success) {
        // Surface failures to the UI (retry) instead of ending the list silently.
        return LoadResult.Error(IOException(response.error ?: "Unable to load news"))
      }
      val items = response.data?.newsItems.orEmpty()
      LoadResult.Page(
        data = items,
        prevKey = if (nextPage == 1) null else nextPage - 1,
        nextKey = if (items.isEmpty()) null else response.data?.currentPage?.plus(1),
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      LoadResult.Error(e)
    }
  }
}