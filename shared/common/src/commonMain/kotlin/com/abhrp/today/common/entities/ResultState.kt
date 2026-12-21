package com.abhrp.today.common.entities

sealed class ResultState<T>(val data: T? = null, val error: String? = null) {
  class Success<T>(data: T) : ResultState<T>(data = data)

  /** Always carries a message, so an error can never render as an empty screen. */
  class Error<T>(error: String? = null) :
    ResultState<T>(error = error?.takeIf { it.isNotBlank() } ?: UNKNOWN_ERROR)

  companion object {
    const val UNKNOWN_ERROR = "Please try again."
  }
}
