package com.abhrp.today.remote.config

// OkHttp reports every connection problem as java.io.IOException, which the common check covers.
internal actual fun Throwable.isPlatformNetworkFailure(): Boolean = false
