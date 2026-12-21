package com.abhrp.today.android.feed.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.usecase.GetNewsUseCase
import kotlinx.coroutines.flow.Flow

internal class FeedViewModel(getNews: GetNewsUseCase) : ViewModel() {
  val newsItems: Flow<PagingData<NewsItem>> =
    Pager(PagingConfig(pageSize = FeedQuery.DEFAULT_PAGE_SIZE)) { NewsItemsSource(getNews) }
      .flow
      .cachedIn(viewModelScope)
}
