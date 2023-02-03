package com.abhrp.today.domain.repository

import com.abhrp.today.common.entities.news_feed.NewsRequest
import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse

interface NewsRepository {
  suspend fun getNews(request: NewsRequest): ResultState<NewsResponse>
}