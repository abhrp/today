package com.abhrp.today.android.feed.presentation

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.abhrp.today.common.entities.news_feed.NewsItem
import com.abhrp.today.common.entities.ResultState.Success
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor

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