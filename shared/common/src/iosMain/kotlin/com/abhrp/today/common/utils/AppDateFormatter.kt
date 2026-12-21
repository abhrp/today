package com.abhrp.today.common.utils

import kotlin.time.Clock
import kotlin.time.Instant
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.currentLocale
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.localTimeZone

actual object AppDateFormatter {
  actual fun getFormattedDate(instant: Instant): String = format(instant, "dd MMM yyyy")

  actual fun getFormattedDateTime(instant: Instant): String = format(instant, "dd MMM yyyy h:mm a")

  actual fun getCurrentFormattedDate(): String = getFormattedDate(Clock.System.now())

  private fun format(instant: Instant, pattern: String): String {
    val formatter = NSDateFormatter().apply {
      dateFormat = pattern
      locale = NSLocale.currentLocale
      timeZone = NSTimeZone.localTimeZone
    }
    val date = NSDate.dateWithTimeIntervalSince1970(instant.toEpochMilliseconds() / 1000.0)
    return formatter.stringFromDate(date)
  }
}
