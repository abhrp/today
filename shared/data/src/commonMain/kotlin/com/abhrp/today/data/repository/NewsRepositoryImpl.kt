package com.abhrp.today.data.repository

import com.abhrp.today.common.entities.news_feed.NewsRequest
import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.data.store.feed.NewsRemote
import com.abhrp.today.domain.repository.NewsRepository

class NewsRepositoryImpl(private val newsRemote: NewsRemote) : NewsRepository {
  override suspend fun getNews(request: NewsRequest): ResultState<NewsResponse> {
    return newsRemote.getNews(request)
  }
}