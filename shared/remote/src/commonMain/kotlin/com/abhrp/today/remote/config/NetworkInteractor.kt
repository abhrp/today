package com.abhrp.today.remote.config

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.logging.AppLogger
import io.ktor.client.request.get
import io.ktor.http.parametersOf

class NetworkInteractor(
  apiConfig: ApiConfig,
  val responseProcessor: ResponseProcessor
) {
  val client = apiConfig.httpClient

  suspend inline fun <reified T : Any> executeGET(
    request: String,
    query: Map<String, String>? = null,
  ): ResultState<T> {
    try {
      val response = client.get(request) {
        query?.forEach {
          parametersOf(it.key, it.value)
        }
      }
      return responseProcessor.process(response)
    } catch (e: Exception) {
      AppLogger.e("GET request failed", e)
      return ResultState.Error(e.message)
    }
  }
}
