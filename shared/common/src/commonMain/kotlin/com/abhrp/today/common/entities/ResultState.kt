package com.abhrp.today.common.entities

sealed class ResultState<T>(val data: T? = null, val error: String? = null) {
  class Success<T>(data: T) : ResultState<T>(data = data)
  class Error<T>(error: String?) : ResultState<T>(error = error)
}