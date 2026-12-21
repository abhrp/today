package com.abhrp.today.data.repository

import com.abhrp.today.common.entities.news_feed.NewsRequest
import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.data.store.feed.NewsCache
import com.abhrp.today.data.store.feed.NewsRemote
import com.abhrp.today.domain.repository.NewsRepository

class NewsRepositoryImpl(private val newsRemote: NewsRemote, private val newsCache: NewsCache) : NewsRepository {
  /**
   * Remote first. Each page is cached under its page number; when the network fails, the cached
   * copy of that page is served instead, so the last feed seen stays readable offline.
   */
  override suspend fun getNews(request: NewsRequest): ResultState<NewsResponse> {
    val newsResponse = newsRemote.getNews(request)
    if (newsResponse is ResultState.Success) {
      val data = newsResponse.data ?: return newsResponse
      if (data.currentPage == 1) {
        newsCache.removeAllNewsItems()
      }
      newsCache.saveAllNewsItem(data.newsItems, pageNo = data.currentPage)
      return newsResponse
    }
    val cached = newsCache.getNewsItems(request.pageNo)
    if (cached.isEmpty()) return newsResponse
    return ResultState.Success(
      NewsResponse(
        total = cached.size,
        pages = request.pageNo,
        pageSize = request.pageSize,
        currentPage = request.pageNo,
        newsItems = cached,
      )
    )
  }
}
