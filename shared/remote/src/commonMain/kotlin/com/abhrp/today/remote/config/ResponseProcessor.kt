package com.abhrp.today.remote.config

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.logging.AppLogger
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import kotlin.coroutines.cancellation.CancellationException

class ResponseProcessor {

  suspend inline fun <reified T : Any> process(response: HttpResponse): ResultState<T> {
    try {
      if (response.status.value in 200..299) {
        return ResultState.Success(response.body())
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      val error = e.message
      AppLogger.e("Error while processing response ", e)
      return ResultState.Error(error)
    }

    val error: Error = response.body()
    AppLogger.e("Error in network response: ${error.message ?: ""}")
    return ResultState.Error(error.message)
  }

}