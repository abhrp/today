package com.abhrp.today.remote.config

import com.abhrp.today.common.models.NewsResponse
import com.abhrp.today.common.models.ResultState
import io.ktor.client.request.get

internal class NewsApiImpl(apiConfig: ApiConfig, private val responseProcessor: ResponseProcessor): NewsApi {
  private val client = apiConfig.httpClient

  override suspend fun getAllNews(): ResultState<NewsResponse> {
      return responseProcessor.process(response = client.get("news"))
  }
}