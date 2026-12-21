package com.abhrp.today.remote.config

import com.abhrp.today.common.entities.Request
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.logging.AppLogger
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import kotlin.coroutines.cancellation.CancellationException

class NetworkInteractor(
  val client: HttpClient,
  val responseProcessor: ResponseProcessor,
) {
  constructor(apiConfig: ApiConfig, responseProcessor: ResponseProcessor) :
    this(apiConfig.httpClient, responseProcessor)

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
    } catch (e: CancellationException) {
      // Never turn cancellation into a result: the caller's scope must stop.
      throw e
    } catch (e: Exception) {
      AppLogger.e("GET request failed", e)
      ResultState.Error(e.message)
    }
  }
}
