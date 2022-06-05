package com.abhrp.today.remote.config

import com.abhrp.today.common.models.ResultState
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse

internal class ResponseProcessor {

  suspend inline fun<reified T> process(response: HttpResponse): ResultState<T> {
    try {
      if (response.status.value in 200..299) {
        return ResultState.Success(response.body())
      }
    } catch (e: Exception) {
      val error = e.message
      return ResultState.Error(error)
    }

    val error: Error = response.body()
    return ResultState.Error(error.message)
  }

}