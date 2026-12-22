package com.abhrp.today.ui.feed.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.abhrp.today.domain.model.LocalNews
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.result.map
import com.abhrp.today.domain.usecase.GetLocalNewsUseCase
import com.abhrp.today.ui.stories.pagedStories
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The full list behind "See all". */
internal class LocalNewsViewModel(getLocalNews: GetLocalNewsUseCase) : ViewModel() {
  private val _news = MutableStateFlow<LocalNews?>(null)

  /** The page loaded last, for the name of the place; null until there is one. */
  val news: StateFlow<LocalNews?> = _news.asStateFlow()

  val stories: Flow<PagingData<NewsItem>> = pagedStories { pageNo ->
    val result = getLocalNews(pageNo)
    if (result is Outcome.Success) _news.value = result.value
    result.map { it.page }
  }.cachedIn(viewModelScope)
}
