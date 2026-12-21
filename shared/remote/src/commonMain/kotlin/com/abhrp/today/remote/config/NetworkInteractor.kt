package com.abhrp.today.remote.config

import com.abhrp.today.common.entities.Request
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.logging.AppLogger
import io.ktor.client.HttpClient
import io.ktor.client.plugins.ResponseException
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
      failure(e)
    }
  }

  @PublishedApi
  internal fun <T> failure(e: Exception): ResultState<T> {
    val message = describeFailure(e)
    // The throwable is not logged: Ktor puts the full request URL, API key included, in its
    // exception messages, and a stack trace would carry that into logcat.
    AppLogger.e("GET request failed: ${e::class.simpleName}: $message")
    return ResultState.Error(message)
  }
}

/** A message that is safe to log and to show to the user. */
internal fun describeFailure(e: Exception): String = when (e) {
  is ResponseException -> "The server returned an error (HTTP ${e.response.status.value})."
  else -> e.message?.let(::redactSecrets) ?: "Network request failed."
}
