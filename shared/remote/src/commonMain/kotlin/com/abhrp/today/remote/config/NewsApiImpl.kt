package com.abhrp.today.remote.config

import com.abhrp.today.common.models.NewsResponse
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class NewsApiImpl(apiConfig: ApiConfig): NewsApi {
  private val client = apiConfig.httpClient

  override suspend fun getAllNews(): NewsResponse {
    return client.get("news").body()
  }
}