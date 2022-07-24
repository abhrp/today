package com.abhrp.today.android.feed.presentation

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.abhrp.today.common.entities.NewsItem
import com.abhrp.today.common.entities.ResultState.Success
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import java.lang.Exception
import javax.inject.Inject

class NewsItemsSource @Inject constructor(private val getNewsInteractor: GetNewsInteractor): PagingSource<Int, NewsItem>() {
  override fun getRefreshKey(state: PagingState<Int, NewsItem>): Int? {
    return state.anchorPosition
  }

  override suspend fun load(params: LoadParams<Int>): LoadResult<Int, NewsItem> {
    return try {
      when(val response = getNewsInteractor.execute()) {
        is Success -> {
          LoadResult.Page(
            data = response.data?.newsItems.orEmpty(),
            prevKey = null,
            nextKey = 2,
          )
        }
        else -> {
          LoadResult.Page(
            data = emptyList(),
            prevKey = null,
            nextKey = null
          )
        }
      }
    } catch (e: Exception) {
      LoadResult.Error(e)
    }
  }

}