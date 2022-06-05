package com.abhrp.today.android.feed.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhrp.today.android.core.dispatchers.AppDispatcher
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.android.core.resource.ViewState.Empty
import com.abhrp.today.android.core.resource.ViewState.Loading
import com.abhrp.today.android.feed.mapper.NewsFeedMapper
import com.abhrp.today.common.models.NewsItem
import com.abhrp.today.common.models.ResultState
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
internal class FeedViewModel @Inject constructor(
  private val dispatcher: AppDispatcher,
  private val getNewsInteractor: GetNewsInteractor,
  private val newsFeedMapper: NewsFeedMapper,
): ViewModel() {
    private val _newsFeedFlow = MutableStateFlow<ViewState<List<NewsItem>>>(Empty())
    val newsFeedFlow = _newsFeedFlow

    init {
      fetchFeed()
    }

    fun fetchFeed() {
      _newsFeedFlow.value = Loading()
      viewModelScope.launch(dispatcher.io()) {
          when(val resource = getNewsInteractor.getNews()) {
            is ResultState.Success -> {
              val data = resource.data
              if (data != null) {
                val list = newsFeedMapper.map(data)
                _newsFeedFlow.value = ViewState.Success(list)
              } else {
                _newsFeedFlow.value = Empty()
              }
            }
            else -> {
              _newsFeedFlow.value = ViewState.Error(resource.error)
            }
          }
      }
    }
}