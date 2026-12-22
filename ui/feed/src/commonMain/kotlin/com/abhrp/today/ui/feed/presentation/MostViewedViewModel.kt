package com.abhrp.today.ui.feed.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetTopStoriesUseCase
import com.abhrp.today.ui.core.resource.ViewState
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class MostViewedViewModel(private val getTopStories: GetTopStoriesUseCase) : ViewModel() {
  private val _state = MutableStateFlow<ViewState<List<NewsItem>>>(ViewState.Loading)
  val state: StateFlow<ViewState<List<NewsItem>>> = _state.asStateFlow()

  init {
    load()
  }

  fun load() {
    _state.value = ViewState.Loading
    viewModelScope.launch {
      _state.value = try {
        when (val result = getTopStories()) {
          is Outcome.Success -> ViewState.Success(result.value.mostViewed)
          is Outcome.Failure -> ViewState.Error(result.error)
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        AppLogger.e("Failed to load most viewed stories", e)
        ViewState.Error(DomainError.Unknown)
      }
    }
  }
}
