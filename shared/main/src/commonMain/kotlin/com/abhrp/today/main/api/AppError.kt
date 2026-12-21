package com.abhrp.today.main.api

import com.abhrp.today.domain.result.DomainError

/** Mirrors DomainError as an enum, which Swift can switch over. */
enum class ErrorKind { NETWORK, HTTP, PARSING, NOT_FOUND, UNKNOWN }

/**
 * The only failure the iOS API throws (besides cancellation). Swift reads it from the NSError's
 * kotlinException and turns [kind] into a localized message.
 */
class AppError(val kind: ErrorKind, val httpCode: Int = 0) : Exception("$kind${if (httpCode != 0) " $httpCode" else ""}")

internal fun DomainError.toAppError(): AppError = when (this) {
  DomainError.Network -> AppError(ErrorKind.NETWORK)
  is DomainError.Http -> AppError(ErrorKind.HTTP, code)
  DomainError.Parsing -> AppError(ErrorKind.PARSING)
  DomainError.NotFound -> AppError(ErrorKind.NOT_FOUND)
  DomainError.Unknown -> AppError(ErrorKind.UNKNOWN)
}
