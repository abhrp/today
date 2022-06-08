package com.abhrp.today.android.core.resource

sealed class ViewState<T>(val data: T? = null, val error: String? = null) {
  class Loading<T> : ViewState<T>()
  class Empty<T> : ViewState<T>()
  class Success<T>(data: T) : ViewState<T>(data = data)
  class Error<T>(error: String?) : ViewState<T>(error = error)
}