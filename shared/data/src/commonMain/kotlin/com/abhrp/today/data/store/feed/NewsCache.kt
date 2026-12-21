package com.abhrp.today.data.store.feed

import com.abhrp.today.common.entities.news_feed.NewsItem

interface NewsCache {
  suspend fun saveAllNewsItem(list: List<NewsItem>, pageNo: Int)

  /** Items cached for one feed page, in the order the server returned them. */
  suspend fun getNewsItems(pageNo: Int): List<NewsItem>

  suspend fun removeAllNewsItems()
}
