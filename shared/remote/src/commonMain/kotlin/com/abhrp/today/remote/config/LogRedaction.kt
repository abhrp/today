package com.abhrp.today.remote.config

private const val REDACTED = "***"

private val apiKeyQueryParam = Regex("""(\b${NetworkConstants.API_KEY_PARAM}=)[^&\s#]+""")

/** Masks the API key wherever a request URL appears in a log line. */
internal fun redactSecrets(message: String): String =
  apiKeyQueryParam.replace(message) { "${it.groupValues[1]}$REDACTED" }
