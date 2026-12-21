package com.abhrp.today.common.logging

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Severity
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame

class AppLoggerTest {
  private class Entry(val severity: Severity, val message: String, val throwable: Throwable?)

  private class RecordingWriter : LogWriter() {
    val entries = mutableListOf<Entry>()
    override fun log(severity: Severity, message: String, tag: String, throwable: Throwable?) {
      entries += Entry(severity, message, throwable)
    }
  }

  private val writer = RecordingWriter()
  private val secretUrl = "https://example.com/news?api_key=SECRET"

  @AfterTest
  fun reset() = AppLogger.configure(verbose = false, writers = emptyList())

  private fun logEverything() {
    AppLogger.v("verbose")
    AppLogger.d("debug")
    AppLogger.i("info")
    AppLogger.w("warn")
    AppLogger.e("error")
  }

  @Test
  fun releaseKeepsOnlyWarningsAndErrors() {
    AppLogger.configure(verbose = false, writers = listOf(writer))
    logEverything()
    assertEquals(listOf("warn", "error"), writer.entries.map { it.message })
  }

  @Test
  fun releaseLeavesOutExceptionMessageAndStackTrace() {
    AppLogger.configure(verbose = false, writers = listOf(writer))
    AppLogger.e("Request failed", IllegalStateException("GET $secretUrl"))

    val entry = writer.entries.single()
    assertEquals("Request failed (IllegalStateException)", entry.message)
    assertNull(entry.throwable)
    assertFalse("SECRET" in entry.message)
  }

  @Test
  fun debugKeepsEverythingIncludingTheThrowable() {
    AppLogger.configure(verbose = true, writers = listOf(writer))
    logEverything()
    val failure = IllegalStateException("boom")
    AppLogger.e("Request failed", failure)

    assertEquals(listOf("verbose", "debug", "info", "warn", "error", "Request failed"), writer.entries.map { it.message })
    assertSame(failure, writer.entries.last().throwable)
  }
}
