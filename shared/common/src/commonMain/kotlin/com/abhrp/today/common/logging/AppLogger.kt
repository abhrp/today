package com.abhrp.today.common.logging

import co.touchlab.kermit.Logger
import co.touchlab.kermit.StaticConfig

object AppLogger {
  private val loggerConfig by lazy { StaticConfig() }
  private val logger by lazy { Logger(loggerConfig, tag = "Today") }

  fun v(message: String) = logger.v(message)

  fun i(message: String) = logger.i(message)

  fun d(message: String) = logger.d(message)

  fun e(message: String) = logger.e(message)

  fun e(message: String, throwable: Throwable) = logger.e(message, throwable)
}
