package com.abhrp.today.remote.config

import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.ContentConvertException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

class NetworkInteractor(@PublishedApi internal val client: HttpClient) {
  constructor(apiConfig: ApiConfig) : this(apiConfig.httpClient)

  /**
   * GETs [path] (relative to the base URL) and decodes the body. Failures come back as a
   * [DomainError]; non-2xx responses arrive here as ResponseException because the client uses
   * `expectSuccess = true`.
   */
  suspend inline fun <reified T : Any> executeGET(
    path: String,
    query: Map<String, String> = emptyMap(),
  ): Outcome<T> {
    return try {
      val response = client.get(path) {
        url { query.forEach { (name, value) -> parameters.append(name, value) } }
      }
      Outcome.Success(response.body<T>())
    } catch (e: CancellationException) {
      // Never turn cancellation into a result: the caller's scope must stop.
      throw e
    } catch (e: Exception) {
      failure(e)
    }
  }

  @PublishedApi
  internal fun failure(e: Exception): Outcome.Failure {
    val error = e.toDomainError()
    // Only the exception type is logged: Ktor puts the full request URL, API key included, in
    // its exception messages.
    AppLogger.e("GET request failed: ${e::class.simpleName} -> $error")
    return Outcome.Failure(error)
  }
}

internal fun Throwable.toDomainError(): DomainError = when (this) {
  is ResponseException -> when (response.status) {
    HttpStatusCode.NotFound -> DomainError.NotFound
    else -> DomainError.Http(response.status.value)
  }
  is SerializationException, is ContentConvertException, is NoTransformationFoundException -> DomainError.Parsing
  is HttpRequestTimeoutException, is IOException -> DomainError.Network
  else -> if (isPlatformNetworkFailure()) DomainError.Network else DomainError.Unknown
}

/** Engine-specific connection failures that are not kotlinx.io IOExceptions. */
internal expect fun Throwable.isPlatformNetworkFailure(): Boolean
