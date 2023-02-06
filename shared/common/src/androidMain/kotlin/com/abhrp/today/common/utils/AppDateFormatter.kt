package com.abhrp.today.common.utils

import java.text.SimpleDateFormat
import java.util.*
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.toJavaInstant
import kotlin.time.Duration.Companion.days

actual object AppDateFormatter {
  actual fun getFormattedDate(instant: Instant): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    formatter.timeZone = TimeZone.getDefault()
    return formatter.format(Date.from(instant.toJavaInstant()))
  }

  actual fun getFormattedDateTime(instant: Instant): String {
    val formatter = SimpleDateFormat("dd MMM yyyy h:mm a", Locale.getDefault())
    formatter.timeZone = TimeZone.getDefault()
    return formatter.format(Date.from(instant.toJavaInstant()))
  }
  actual fun getCurrentFormattedDate(): String =
    getFormattedDate(Clock.System.now())

  actual fun getPastDateInDays(days: Int, format: String): String {
    val instant = Clock.System.now().minus(days.days)
    val formatter = SimpleDateFormat(format, Locale.getDefault())
    formatter.timeZone = TimeZone.getDefault()
    return formatter.format(Date.from(instant.toJavaInstant()))
  }
}