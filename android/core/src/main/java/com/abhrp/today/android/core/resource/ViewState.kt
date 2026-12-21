package com.abhrp.today.android.core.resource

import com.abhrp.today.domain.result.DomainError

/** What a screen shows. An error always carries a [DomainError], so it always has a message. */
sealed interface ViewState<out T> {
  data object Loading : ViewState<Nothing>

  data class Success<out T>(val data: T) : ViewState<T>

  data class Error(val error: DomainError) : ViewState<Nothing>
}
