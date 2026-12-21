package com.abhrp.today.domain.result

/** Result of an operation that can fail in a way the user should hear about. */
sealed interface Outcome<out T> {
  data class Success<out T>(val value: T) : Outcome<T>
  data class Failure(val error: DomainError) : Outcome<Nothing>
}

/** Why an operation failed. Presentation turns these into messages and recovery actions. */
sealed interface DomainError {
  /** No connection, DNS failure or timeout: retrying later may work. */
  data object Network : DomainError

  /** The server answered with an error status other than 404. */
  data class Http(val code: Int) : DomainError

  /** The server's response could not be read. */
  data object Parsing : DomainError

  /** The requested item does not exist (HTTP 404, or no longer in the local cache). */
  data object NotFound : DomainError

  data object Unknown : DomainError
}
