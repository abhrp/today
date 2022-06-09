package com.abhrp.today.android.feed.mapper

import com.abhrp.today.android.core.mapper.ResourceMapper
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.android.feed.entities.FeedViewItem
import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState
import javax.inject.Inject

internal class NewsFeedMapper @Inject constructor() :
  ResourceMapper<ResultState<NewsResponse>, ViewState<List<FeedViewItem>>> {

  override suspend fun map(resource: ResultState<NewsResponse>): ViewState<List<FeedViewItem>> {
    val data = resource.data
    if (data != null) {
      val list = mutableListOf<FeedViewItem>()
      data.newsItems.forEach {
        list.add(
          FeedViewItem(
            id = it.id,
            type = it.type,
            title = it.title,
            url = it.url,
            imageUrl = it.imageUrl,
            sectionName = it.sectionName,
            date = it.date,
          )
        )
      }
      if (list.isNotEmpty()) {
        return ViewState.Success(data = list)
      }
    }
    return ViewState.Empty()
  }

}