package com.abhrp.today.android.core.resource

import com.abhrp.today.common.entities.ResultState

sealed class ViewState<T>(val data: T? = null, val error: String? = null) {
  class Loading<T> : ViewState<T>()
  class Empty<T> : ViewState<T>()
  class Success<T>(data: T) : ViewState<T>(data = data)

  /** Always carries a message, so an error can never render as an empty screen. */
  class Error<T>(error: String? = null) :
    ViewState<T>(error = error?.takeIf { it.isNotBlank() } ?: ResultState.UNKNOWN_ERROR)
}
