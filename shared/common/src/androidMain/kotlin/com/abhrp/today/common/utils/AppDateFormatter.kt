package com.abhrp.today.common.utils

import java.text.SimpleDateFormat
import java.time.Duration
import java.util.*
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.toJavaInstant

actual object AppDateFormatter {
  actual fun getFormattedDate(instant: Instant): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    formatter.timeZone = TimeZone.getDefault()
    return formatter.format(Date.from(instant.toJavaInstant()))
  }

  actual fun getCurrentFormattedDate(): String {
    val now = Clock.System.now().toJavaInstant()
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    formatter.timeZone = TimeZone.getDefault()
    return formatter.format(Date.from(now))
  }
}