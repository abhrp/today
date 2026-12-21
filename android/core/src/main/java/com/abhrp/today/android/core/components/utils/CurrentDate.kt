package com.abhrp.today.android.core.components.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import com.abhrp.today.common.utils.AppDateFormatter
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.delay
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/**
 * Today's date, formatted for display, that changes when the day does.
 * Re-checks at the next local midnight, and at least once a minute so a clock or time zone
 * change is picked up too. Recomposition only happens when the text actually changes.
 */
@Composable
fun rememberCurrentDate(clock: Clock = Clock.System): State<String> =
  produceState(initialValue = AppDateFormatter.getFormattedDate(clock.now())) {
    while (true) {
      value = AppDateFormatter.getFormattedDate(clock.now())
      val untilMidnight = timeUntilNextMidnight(clock.now(), TimeZoneContext.System.currentTimeZone())
      delay(minOf(untilMidnight, 1.minutes))
    }
  }

/** Time from [now] until the start of the next day in [timeZone]. Always positive. */
internal fun timeUntilNextMidnight(now: Instant, timeZone: TimeZone): Duration {
  val tomorrow = now.toLocalDateTime(timeZone).date.plus(DatePeriod(days = 1))
  return tomorrow.atStartOfDayIn(timeZone) - now
}
