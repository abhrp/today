package com.abhrp.today.android.feed.presentation

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.abhrp.today.android.core.dispatchers.AppDispatcher
import com.abhrp.today.common.entities.NewsItem
import com.abhrp.today.common.entities.NewsRequest
import com.abhrp.today.common.entities.ResultState.Success
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import java.lang.Exception

class NewsItemsSource(
  private val getNewsInteractor: GetNewsInteractor,
): PagingSource<Int, NewsItem>() {

  override fun getRefreshKey(state: PagingState<Int, NewsItem>): Int? {
    return state.anchorPosition
  }

  override suspend fun load(params: LoadParams<Int>): LoadResult<Int, NewsItem> {
    return try {
      val nextPage = params.key ?: 1
      val response = getNewsInteractor.execute(pageNo = nextPage)
      val items = response.data?.newsItems.orEmpty()
      if (response is Success && items.isNotEmpty()) {
        LoadResult.Page(
          data = items,
          prevKey = if (nextPage == 1) null else nextPage - 1,
          nextKey = response.data?.currentPage?.plus(1),
        )
      } else {
        LoadResult.Page(
          data = items,
          prevKey = null,
          nextKey = null,
        )
      }
    } catch (e: Exception) {
      LoadResult.Error(e)
    }
  }
}