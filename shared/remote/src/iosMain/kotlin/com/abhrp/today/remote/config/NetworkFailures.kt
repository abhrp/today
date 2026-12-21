package com.abhrp.today.remote.config

import io.ktor.client.engine.darwin.DarwinHttpRequestException

// The Darwin engine wraps NSURLSession errors (offline, DNS, TLS) in its own exception.
internal actual fun Throwable.isPlatformNetworkFailure(): Boolean = this is DarwinHttpRequestException
