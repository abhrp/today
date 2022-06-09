package com.abhrp.today.android.core.utils

import com.abhrp.today.common.utils.AppDateFormatter
import java.time.Duration
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.toJavaInstant

object UiDateFormatter {

  fun getElapsedTime(instant: Instant): String {
    val durationBetween = Duration.between(instant.toJavaInstant(), Clock.System.now().toJavaInstant())
    val daysDiff = durationBetween.toDays().toInt()
    return when {
      daysDiff == 0 -> {
        val hoursDiff = durationBetween.toHours().toInt()
        val minsDiff = durationBetween.toMinutes().toInt()
        val secsDiff = durationBetween.toSeconds().toInt()

        if (hoursDiff == 0) {
          if (minsDiff == 0) {
            "$secsDiff seconds ago"
          } else {
            "$minsDiff mins ago"
          }
        } else {
          "$hoursDiff hours ago"
        }
      }
      daysDiff > 0 -> {
        if (daysDiff == 1) {
          "$daysDiff day ago"
        } else {
          AppDateFormatter.getFormattedDate(instant)
        }
      }
      else -> AppDateFormatter.getFormattedDate(instant)
    }
  }

}