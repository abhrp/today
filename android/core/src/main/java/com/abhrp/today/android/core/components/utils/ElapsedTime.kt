package com.abhrp.today.android.core.components.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.abhrp.today.android.core.R
import com.abhrp.today.common.utils.AppDateFormatter
import java.time.Duration
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.toJavaInstant

@OptIn(ExperimentalComposeUiApi::class)
@Composable
@ReadOnlyComposable
fun elapsedTime(instant: Instant): String {
  val durationBetween =
    Duration.between(instant.toJavaInstant(), Clock.System.now().toJavaInstant())
  val daysDiff = durationBetween.toDays().toInt()
  val formattedDate = AppDateFormatter.getFormattedDate(instant)
  return when {
    daysDiff == 0 -> {
      val hoursDiff = durationBetween.toHours().toInt()
      val minsDiff = durationBetween.toMinutes().toInt()
      val secsDiff = durationBetween.toSeconds().toInt()

      if (hoursDiff == 0) {
        if (minsDiff == 0) {
          pluralStringResource(id = R.plurals.seconds_ago, count = secsDiff, secsDiff)
        } else {
          pluralStringResource(id = R.plurals.mins_ago, count = minsDiff, minsDiff)
        }
      } else {
        pluralStringResource(id = R.plurals.hours_ago, count = hoursDiff, hoursDiff)
      }
    }
    daysDiff > 0 -> {
      if (daysDiff == 1) {
        stringResource(id = R.string.day_ago)
      } else {
        formattedDate
      }
    }
    else -> formattedDate
  }
}