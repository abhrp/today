package com.abhrp.today

import com.abhrp.today.config.NewsApi
import com.abhrp.today.model.NewsResponse

class NewsRepositoryImpl(private val api: NewsApi): NewsRepository {
  override suspend fun getNews(): NewsResponse {
    return api.getAllNews()
  }
}