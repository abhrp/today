package com.abhrp.today.remote.config

import com.abhrp.today.common.entities.Request
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.logging.AppLogger
import io.ktor.client.request.get
import io.ktor.client.request.request
import io.ktor.client.statement.request
import io.ktor.http.HttpMethod
import io.ktor.http.parametersOf

class NetworkInteractor(
  apiConfig: ApiConfig,
  val responseProcessor: ResponseProcessor
) {
  val client = apiConfig.httpClient

  suspend inline fun <reified T : Any> executeGET(
    url: String,
    request: Request? = null,
  ): ResultState<T> {
    return try {
      val response = client.get(url) {
        url {
          request?.toQueryMap()?.forEach {
            parameters.append(it.key, it.value)
          }
        }
      }
      responseProcessor.process(response)
    } catch (e: Exception) {
      AppLogger.e("GET request failed", e)
      ResultState.Error(e.message)
    }
  }
}
