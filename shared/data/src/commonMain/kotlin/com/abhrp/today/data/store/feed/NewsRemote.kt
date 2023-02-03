package com.abhrp.today.data.store.feed

import com.abhrp.today.common.entities.news_feed.NewsRequest
import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.common.entities.ResultState

interface NewsRemote {
  suspend fun getNews(request: NewsRequest): ResultState<NewsResponse>
}