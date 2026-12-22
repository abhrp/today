package com.abhrp.today.remote.config

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondOk
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.header
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class LogRedactionTest {

  @Test
  fun masksApiKeyAnywhereInUrl() {
    assertEquals(
      "REQUEST: https://host/today/news?pageNo=1&api_key=***&pageSize=20",
      redactSecrets("REQUEST: https://host/today/news?pageNo=1&api_key=3b7f-secret&pageSize=20"),
    )
    assertEquals("FROM: https://host/a?api_key=***", redactSecrets("FROM: https://host/a?api_key=3b7f-secret"))
    assertEquals("no secrets here", redactSecrets("no secrets here"))
  }

  @Test
  fun masksWhatTheReaderSearchedFor() {
    assertEquals(
      "REQUEST: https://host/search?q=***&orderBy=newest&api_key=***",
      redactSecrets("REQUEST: https://host/search?q=back+pain&orderBy=newest&api_key=3b7f-secret"),
    )
  }

  @Test
  fun masksWhereTheReaderIs() {
    assertEquals(
      "https://host/news/location?city=***&country=***&pageNo=1",
      redactSecrets("https://host/news/location?city=Berlin&country=DE&pageNo=1"),
    )
  }

  @Test
  fun ktorLogOutputContainsNeitherKeyNorDeviceId() = runTest {
    val lines = mutableListOf<String>()
    val client = HttpClient(MockEngine { respondOk("{}") }) {
      install(Logging) {
        level = LogLevel.ALL
        logger = object : Logger {
          override fun log(message: String) {
            lines += redactSecrets(message)
          }
        }
        sanitizeHeader { it.equals(NetworkConstants.DEVICE_IDENTIFIER, ignoreCase = true) }
      }
    }

    client.get("https://host/today/news?api_key=3b7f-secret") {
      header(NetworkConstants.DEVICE_IDENTIFIER, "device-uuid-123")
    }

    val log = lines.joinToString("\n")
    assertTrue(log.contains("api_key=***"), log)
    assertFalse(log.contains("3b7f-secret"), log)
    assertFalse(log.contains("device-uuid-123"), log)
  }
}
