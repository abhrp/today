package com.abhrp.today.remote.config

private const val REDACTED = "***"

// The key, and what tells about the reader rather than the request.
private val privateParams = listOf(
  NetworkConstants.API_KEY_PARAM,
  NetworkConstants.SEARCH_TEXT_PARAM,
  NetworkConstants.CITY_PARAM,
  NetworkConstants.COUNTRY_PARAM,
)

private val privateQueryParam = Regex("""([?&](?:${privateParams.joinToString("|")})=)[^&\s#]+""")

/** Masks the values of [privateParams] wherever a request URL appears in a log line. */
internal fun redactSecrets(message: String): String =
  privateQueryParam.replace(message) { "${it.groupValues[1]}$REDACTED" }
