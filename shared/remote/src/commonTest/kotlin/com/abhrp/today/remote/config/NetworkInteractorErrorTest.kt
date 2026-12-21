package com.abhrp.today.remote.config

import com.abhrp.today.common.entities.ResultState
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class NetworkInteractorErrorTest {

  private fun interactor(engine: MockEngine) =
    NetworkInteractor(HttpClient(engine) { expectSuccess = true }, ResponseProcessor())

  @Test
  fun successReturnsBody() = runTest {
    val result = interactor(MockEngine { respond("hello") }).executeGET<String>("news")

    assertIs<ResultState.Success<String>>(result)
    assertEquals("hello", result.data)
  }

  @Test
  fun httpErrorBecomesErrorWithStatusAndNoUrl() = runTest {
    val engine = MockEngine { respond("not here", HttpStatusCode.NotFound) }

    val result = interactor(engine).executeGET<String>("https://example.com/news?api_key=secret")

    assertIs<ResultState.Error<String>>(result)
    val error = result.error.orEmpty()
    assertTrue("404" in error, error)
    assertFalse("secret" in error, error)
  }

  @Test
  fun exceptionMessageIsRedacted() = runTest {
    val engine = MockEngine {
      throw IllegalStateException("Request timeout [url=https://example.com/news?api_key=secret&pageNo=1]")
    }

    val result = interactor(engine).executeGET<String>("news")

    assertIs<ResultState.Error<String>>(result)
    val error = result.error.orEmpty()
    assertFalse("secret" in error, error)
    assertTrue("api_key=***" in error, error)
  }

  @Test
  fun exceptionWithoutMessageStillHasError() = runTest {
    val engine = MockEngine { throw IllegalStateException() }

    val result = interactor(engine).executeGET<String>("news")

    assertIs<ResultState.Error<String>>(result)
    assertTrue(!result.error.isNullOrBlank())
  }
}
