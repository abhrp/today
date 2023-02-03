package com.abhrp.today.android.feed.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.abhrp.today.common.entities.news_feed.NewsItem
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

@HiltViewModel
internal class FeedViewModel @Inject constructor(
  private val getNewsInteractor: GetNewsInteractor,
) : ViewModel() {

  private val _newsItems: Flow<PagingData<NewsItem>> = Pager(PagingConfig(pageSize = 20)) {
    NewsItemsSource(getNewsInteractor)
  }.flow.cachedIn(viewModelScope)

  val newsItems = _newsItems
}
