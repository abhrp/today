package com.abhrp.today.ui.core.errors

import androidx.compose.runtime.Composable
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.error_http
import com.abhrp.today.ui.core.resources.error_network
import com.abhrp.today.ui.core.resources.error_not_found
import com.abhrp.today.ui.core.resources.error_parsing
import com.abhrp.today.ui.core.resources.error_unknown
import org.jetbrains.compose.resources.stringResource

/** User-facing text for an error; the wording, not the error type, is presentation's concern. */
@Composable
fun DomainError.message(): String = when (this) {
  DomainError.Network -> stringResource(Res.string.error_network)
  is DomainError.Http -> stringResource(Res.string.error_http, code)
  DomainError.Parsing -> stringResource(Res.string.error_parsing)
  DomainError.NotFound -> stringResource(Res.string.error_not_found)
  DomainError.Unknown -> stringResource(Res.string.error_unknown)
}

/** Carries a [DomainError] through APIs that only accept a Throwable, such as Paging. */
class DomainException(val error: DomainError) : Exception(error.toString())

/** The [DomainError] behind a failure, or [DomainError.Unknown] for anything unexpected. */
fun Throwable.toDomainError(): DomainError = (this as? DomainException)?.error ?: DomainError.Unknown
