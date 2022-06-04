package com.abhrp.today.config

import com.abhrp.today.model.NewsResponse
import io.ktor.client.call.body
import io.ktor.client.request.get

class NewsApi {
  private val client = ApiConfig.httpClient

  suspend fun getAllNews(): NewsResponse {
    return client.get("news").body()
  }
}