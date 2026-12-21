package com.abhrp.today.common.logging

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.StaticConfig
import co.touchlab.kermit.platformLogWriter
import kotlin.concurrent.Volatile

/**
 * App-wide logger.
 *
 * Defaults to release behaviour, so nothing verbose reaches the system log unless a debug build
 * opts in with [configure]: only warnings and errors are written, and exception messages and
 * stack traces are left out because they can carry request URLs or response data.
 */
object AppLogger {
  private const val TAG = "Today"

  @Volatile
  private var verbose = false

  @Volatile
  private var logger = createLogger(verbose = false, writers = listOf(platformLogWriter()))

  /** Call once at startup. Pass true only for debuggable builds. */
  fun configure(verbose: Boolean) = configure(verbose, listOf(platformLogWriter()))

  internal fun configure(verbose: Boolean, writers: List<LogWriter>) {
    this.verbose = verbose
    logger = createLogger(verbose, writers)
  }

  fun v(message: String) = logger.v(message)

  fun d(message: String) = logger.d(message)

  fun i(message: String) = logger.i(message)

  fun w(message: String) = logger.w(message)

  fun e(message: String) = logger.e(message)

  fun e(message: String, throwable: Throwable) {
    if (verbose) {
      logger.e(message, throwable)
    } else {
      logger.e("$message (${throwable::class.simpleName})")
    }
  }

  private fun createLogger(verbose: Boolean, writers: List<LogWriter>) = Logger(
    StaticConfig(
      minSeverity = if (verbose) Severity.Verbose else Severity.Warn,
      logWriterList = writers,
    ),
    tag = TAG,
  )
}
