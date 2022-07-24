package com.abhrp.today.android.feed.presentation

import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.abhrp.today.android.core.dispatchers.AppDispatcher
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.android.core.resource.ViewState.Empty
import com.abhrp.today.android.core.resource.ViewState.Loading
import com.abhrp.today.android.feed.mapper.NewsFeedMapper
import com.abhrp.today.common.entities.NewsItem
import com.abhrp.today.common.entities.NewsRequest
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@HiltViewModel
internal class FeedViewModel @Inject constructor(
  private val dispatcher: AppDispatcher,
  private val getNewsInteractor: GetNewsInteractor,
) : ViewModel() {

  private val _newsItems: Flow<PagingData<NewsItem>> = Pager(PagingConfig(pageSize = 20)) {
    NewsItemsSource(getNewsInteractor)
  }.flow.cachedIn(viewModelScope)

  val newsItems = _newsItems
}
