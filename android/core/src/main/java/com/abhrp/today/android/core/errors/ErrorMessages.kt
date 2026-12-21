package com.abhrp.today.android.core.errors

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abhrp.today.android.core.R
import com.abhrp.today.domain.result.DomainError

/** User-facing text for an error; the wording, not the error type, is presentation's concern. */
@Composable
fun DomainError.message(): String = when (this) {
  DomainError.Network -> stringResource(R.string.error_network)
  is DomainError.Http -> stringResource(R.string.error_http, code)
  DomainError.Parsing -> stringResource(R.string.error_parsing)
  DomainError.NotFound -> stringResource(R.string.error_not_found)
  DomainError.Unknown -> stringResource(R.string.error_unknown)
}

/** Carries a [DomainError] through APIs that only accept a Throwable, such as Paging. */
class DomainException(val error: DomainError) : Exception(error.toString())

/** The [DomainError] behind a failure, or [DomainError.Unknown] for anything unexpected. */
fun Throwable.toDomainError(): DomainError = (this as? DomainException)?.error ?: DomainError.Unknown
