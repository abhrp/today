package com.abhrp.today.android.feed.mapper

import com.abhrp.today.android.core.mapper.ResourceMapper
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.common.entities.news_feed.NewsItem
import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.common.entities.ResultState
import javax.inject.Inject

internal class NewsFeedMapper @Inject constructor() :
  ResourceMapper<ResultState<NewsResponse>, ViewState<List<NewsItem>>> {

  override suspend fun map(resource: ResultState<NewsResponse>): ViewState<List<NewsItem>> {
    val data = resource.data
    if (data != null) {
      val list = data.newsItems
      if (list.isNotEmpty()) {
        return ViewState.Success(data = list)
      }
    }
    return ViewState.Empty()
  }

}