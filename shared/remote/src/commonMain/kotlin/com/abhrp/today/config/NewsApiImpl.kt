package com.abhrp.today.config

import com.abhrp.today.model.NewsResponse
import io.ktor.client.call.body
import io.ktor.client.request.get

class NewsApiImpl(apiConfig: ApiConfig): NewsApi {
  private val client = apiConfig.httpClient

  override suspend fun getAllNews(): NewsResponse {
    return client.get("news").body()
  }
}