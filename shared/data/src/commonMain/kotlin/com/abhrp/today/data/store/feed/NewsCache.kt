package com.abhrp.today.data.store.feed

import com.abhrp.today.common.entities.news_feed.NewsItem

interface NewsCache {
  suspend fun saveAllNewsItem(list: List<NewsItem>)
  suspend fun getAllNewsItem(): List<NewsItem>

  suspend fun removeAllNewsItems()
}