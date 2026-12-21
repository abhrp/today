package com.abhrp.today.remote.config

import com.abhrp.today.common.entities.ResultState
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse

class ResponseProcessor {

  /**
   * Decodes a successful response. Non-2xx responses never reach this point: the client uses
   * `expectSuccess = true`, so Ktor throws a ResponseException that NetworkInteractor handles.
   * Decoding errors propagate to the caller for the same reason.
   */
  suspend inline fun <reified T : Any> process(response: HttpResponse): ResultState<T> =
    ResultState.Success(response.body())
}
