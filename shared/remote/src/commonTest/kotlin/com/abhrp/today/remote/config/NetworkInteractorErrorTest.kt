package com.abhrp.today.remote.config

import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.Serializable

class NetworkInteractorErrorTest {
  @Serializable
  private data class Payload(val value: String)

  private fun interactor(engine: MockEngine) = NetworkInteractor(
    HttpClient(engine) {
      expectSuccess = true
      install(ContentNegotiation) { json() }
    }
  )

  private val jsonHeaders = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())

  private suspend fun outcomeOf(engine: MockEngine) = interactor(engine).executeGET<Payload>("news")

  @Test
  fun successDecodesBody() = runTest {
    val engine = MockEngine { respond("""{"value":"hello"}""", headers = jsonHeaders) }
    assertEquals(Outcome.Success(Payload("hello")), outcomeOf(engine))
  }

  @Test
  fun notFoundIsNotFound() = runTest {
    val engine = MockEngine { respond("not here", HttpStatusCode.NotFound) }
    assertEquals(Outcome.Failure(DomainError.NotFound), outcomeOf(engine))
  }

  @Test
  fun otherHttpErrorsKeepTheirStatus() = runTest {
    val engine = MockEngine { respond("boom", HttpStatusCode.ServiceUnavailable) }
    assertEquals(Outcome.Failure(DomainError.Http(503)), outcomeOf(engine))
  }

  @Test
  fun malformedBodyIsParsingError() = runTest {
    val engine = MockEngine { respond("""{"unexpected":true}""", headers = jsonHeaders) }
    assertEquals(Outcome.Failure(DomainError.Parsing), outcomeOf(engine))
  }

  @Test
  fun connectionFailureIsNetworkError() = runTest {
    val engine = MockEngine { throw IOException("Unable to resolve host") }
    assertEquals(Outcome.Failure(DomainError.Network), outcomeOf(engine))
  }

  @Test
  fun anythingElseIsUnknown() = runTest {
    val engine = MockEngine { throw IllegalStateException("bug") }
    assertEquals(Outcome.Failure(DomainError.Unknown), outcomeOf(engine))
  }
}
