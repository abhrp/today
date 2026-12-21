package com.abhrp.today.android.core.components.utils

import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrentDateTest {

  @Test
  fun justBeforeMidnightIsSecondsAway() {
    val now = Instant.parse("2026-12-21T23:59:30Z")
    assertEquals(30.seconds, timeUntilNextMidnight(now, TimeZone.UTC))
  }

  @Test
  fun midnightItselfWaitsForTheFollowingDay() {
    val now = Instant.parse("2026-12-22T00:00:00Z")
    assertEquals(24.hours, timeUntilNextMidnight(now, TimeZone.UTC))
  }

  @Test
  fun usesLocalMidnightOfTheGivenZone() {
    // 22:30 UTC is 23:30 in Berlin (UTC+1 in winter), so local midnight is 30 minutes away.
    val now = Instant.parse("2026-12-21T22:30:00Z")
    assertEquals(30.minutes, timeUntilNextMidnight(now, TimeZoneContext.System.get("Europe/Berlin")))
  }

  @Test
  fun handlesShortDstDay() {
    // Europe/Berlin springs forward on 2027-03-28; that day has 23 hours.
    val now = Instant.parse("2027-03-27T23:00:00Z") // 00:00 local on 28 March
    assertEquals(23.hours, timeUntilNextMidnight(now, TimeZoneContext.System.get("Europe/Berlin")))
  }
}
