package com.abhrp.today.android.feed.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.abhrp.today.android.core.dispatchers.AppDispatcher
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.android.core.resource.ViewState.Empty
import com.abhrp.today.android.core.resource.ViewState.Loading
import com.abhrp.today.android.feed.mapper.NewsFeedMapper
import com.abhrp.today.common.entities.NewsItem
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
internal class FeedViewModel @Inject constructor(
  private val dispatcher: AppDispatcher,
  private val getNewsInteractor: GetNewsInteractor,
  private val newsFeedMapper: NewsFeedMapper,
) : ViewModel() {
  private val _newsFeedFlow = MutableStateFlow<ViewState<List<NewsItem>>>(Empty())
  val newsFeedFlow = _newsFeedFlow

  val newsItems: Flow<PagingData<NewsItem>> = Pager(PagingConfig(pageSize = 20)) {
    NewsItemsSource(getNewsInteractor)
  }.flow

  init {
    fetchFeed()
  }

  private fun fetchFeed() {
    _newsFeedFlow.value = Loading()
    viewModelScope.launch(dispatcher.io()) {
      when (val resource = getNewsInteractor.execute()) {
        is ResultState.Success -> {
          _newsFeedFlow.value = newsFeedMapper.map(resource)
        }
        else -> {
          _newsFeedFlow.value = ViewState.Error(resource.error)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
  }
}