package com.abhrp.today

import com.abhrp.today.config.NewsApi
import com.abhrp.today.model.NewsResponse

class NewsRepository {
  private val api = NewsApi()

  suspend fun getNews(): NewsResponse {
    return api.getAllNews()
  }
}