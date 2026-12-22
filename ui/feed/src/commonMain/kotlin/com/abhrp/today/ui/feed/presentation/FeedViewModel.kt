package com.abhrp.today.ui.feed.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.usecase.GetNewsUseCase
import com.abhrp.today.ui.stories.pagedStories
import kotlinx.coroutines.flow.Flow

internal class FeedViewModel(getNews: GetNewsUseCase) : ViewModel() {
  val newsItems: Flow<PagingData<NewsItem>> = pagedStories { pageNo -> getNews(pageNo) }.cachedIn(viewModelScope)
}
