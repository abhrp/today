package com.abhrp.today.data.repository

import com.abhrp.today.common.entities.news_feed.NewsRequest
import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.data.store.feed.NewsCache
import com.abhrp.today.data.store.feed.NewsRemote
import com.abhrp.today.domain.repository.NewsRepository

class NewsRepositoryImpl(private val newsRemote: NewsRemote, private val newsCache: NewsCache) : NewsRepository {
  override suspend fun getNews(request: NewsRequest): ResultState<NewsResponse> {
    val newsResponse = newsRemote.getNews(request)
    if (newsResponse is ResultState.Success) {
      val data = newsResponse.data ?: return newsResponse
      if (data.currentPage == 1) {
        newsCache.removeAllNewsItems()
      }
      newsCache.saveAllNewsItem(data.newsItems)
    }
    return newsResponse
  }
}