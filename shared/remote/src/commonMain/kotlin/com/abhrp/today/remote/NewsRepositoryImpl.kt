package com.abhrp.today.remote

import com.abhrp.today.remote.config.NewsApi
import com.abhrp.today.common.models.NewsResponse

internal class NewsRepositoryImpl(private val api: NewsApi): NewsRepository {
  override suspend fun getNews(): NewsResponse {
    return api.getAllNews()
  }
}