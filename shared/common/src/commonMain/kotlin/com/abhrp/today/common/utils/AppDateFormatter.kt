package com.abhrp.today.common.utils

import kotlinx.datetime.Instant

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object AppDateFormatter {
  fun getFormattedDate(instant: Instant): String

  fun getFormattedDateTime(instant: Instant): String
  fun getCurrentFormattedDate(): String
  fun getPastDateInDays(days: Int, format: String): String
}