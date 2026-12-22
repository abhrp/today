package com.abhrp.today.ui.core.utils

import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.hours_ago
import com.abhrp.today.ui.core.resources.mins_ago
import com.abhrp.today.ui.core.resources.seconds_ago
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class ElapsedTimeTest {
  @Test
  fun usesTheLargestWholeUnit() {
    assertEquals(Elapsed.Count(Res.plurals.seconds_ago, 59), elapsed(59.seconds))
    assertEquals(Elapsed.Count(Res.plurals.mins_ago, 1), elapsed(60.seconds))
    assertEquals(Elapsed.Count(Res.plurals.mins_ago, 59), elapsed(59.minutes + 59.seconds))
    assertEquals(Elapsed.Count(Res.plurals.hours_ago, 23), elapsed(23.hours + 59.minutes))
  }

  @Test
  fun showsADateAfterTheFirstDay() {
    assertEquals(Elapsed.OneDay, elapsed(1.days))
    assertEquals(Elapsed.OneDay, elapsed(47.hours))
    assertEquals(Elapsed.Older, elapsed(2.days))
  }

  @Test
  fun futureTimesDoNotGoNegative() {
    assertEquals(Elapsed.Count(Res.plurals.seconds_ago, 0), elapsed((-20).seconds))
  }
}
