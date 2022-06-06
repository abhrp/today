package com.abhrp.today.remote.config

import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState
import io.ktor.client.request.get

class NewsApiImpl(apiConfig: ApiConfig, private val responseProcessor: ResponseProcessor): NewsApi {
  private val client = apiConfig.httpClient

  override suspend fun getAllNews(): ResultState<NewsResponse> {
      return responseProcessor.process(response = client.get("news"))
  }
}