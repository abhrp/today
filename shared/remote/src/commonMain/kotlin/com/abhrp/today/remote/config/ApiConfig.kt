package com.abhrp.today.remote.config

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.URLProtocol
import io.ktor.http.path
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

internal class ApiConfig {
  private val _httpClient = HttpClient {
    expectSuccess = true
    install(ContentNegotiation) {
      json(
        Json {
          prettyPrint = true
          isLenient = true
        }
      )
    }
    HttpResponseValidator {

    }
    install(Logging) {
        level = LogLevel.INFO
    }
    install(HttpTimeout) {
      val timeout = 10000L
      connectTimeoutMillis = timeout
      requestTimeoutMillis = timeout
      socketTimeoutMillis = timeout
    }
    defaultRequest {
      url {
        protocol = URLProtocol.HTTPS
        host = NetworkConstants.BASE_URL
        path(NetworkConstants.BASE_PATH)
        parameters.append("api_key", NetworkConstants.API_KEY)
      }
    }
  }

  val httpClient = _httpClient
}