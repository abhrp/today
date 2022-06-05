package com.abhrp.today.android.feed.mapper

import com.abhrp.today.android.core.mapper.ResourceMapper
import com.abhrp.today.common.models.NewsItem
import com.abhrp.today.common.models.NewsResponse
import javax.inject.Inject

internal class NewsFeedMapper @Inject constructor(): ResourceMapper<NewsResponse, List<NewsItem>> {
  override suspend fun map(data: NewsResponse): List<NewsItem> {
    return data.newsItems
  }
}