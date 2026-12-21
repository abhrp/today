package com.abhrp.today.remote.config

import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.remote.config.NetworkConstants.API_KEY
import com.abhrp.today.remote.config.NetworkConstants.API_KEY_PARAM
import com.abhrp.today.remote.config.NetworkConstants.BASE_PATH
import com.abhrp.today.remote.config.NetworkConstants.BASE_URL
import com.abhrp.today.remote.config.NetworkConstants.DEVICE_IDENTIFIER
import com.abhrp.today.remote.config.NetworkConstants.USER_AGENT
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.headers
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class ApiConfig(private val identity: Identity, private val isDebug: Boolean = false) {
  private val _httpClient = HttpClient {
    expectSuccess = true
    install(HttpCache)
    install(UserAgent) {
      agent = USER_AGENT
    }
    install(ContentNegotiation) {
      json(
        Json {
          prettyPrint = isDebug
          isLenient = true
          ignoreUnknownKeys = true
          coerceInputValues = true
        }
      )
    }
    install(Logging) {
      level = if (isDebug) LogLevel.ALL else LogLevel.NONE
      logger = object : Logger {
        override fun log(message: String) {
          AppLogger.v(redactSecrets(message))
        }
      }
      sanitizeHeader { header -> header.equals(DEVICE_IDENTIFIER, ignoreCase = true) }
    }
    install(HttpTimeout) {
      val timeout = 30000L
      connectTimeoutMillis = timeout
      requestTimeoutMillis = timeout
      socketTimeoutMillis = timeout
    }
    defaultRequest {
      // Trailing slash makes relative endpoints (e.g. "news") resolve under BASE_PATH.
      url(baseUrl())
      url {
        parameters.append(API_KEY_PARAM, API_KEY)
      }
      headers {
        append(DEVICE_IDENTIFIER, identity.getIdentifier())
      }
    }
  }

  val httpClient = _httpClient

  /**
   * Builds "https://<host>/<path>/" from BASE_URL and BASE_PATH.
   * BASE_URL may be a bare host or a full URL, with or without a trailing slash.
   */
  private fun baseUrl(): String = buildString {
    val host = BASE_URL.trim().trimEnd('/')
    append(if ("://" in host) host else "https://$host")
    append('/')
    val path = BASE_PATH.trim().trim('/')
    if (path.isNotEmpty()) append(path).append('/')
  }
}