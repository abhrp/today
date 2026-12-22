package com.abhrp.today.location

import com.abhrp.today.domain.model.Place
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlaceOfTest {
  @Test
  fun keepsWhatTheNewsApiAccepts() {
    assertEquals(Place("Berlin", "DE"), placeOf(" Berlin ", "de"))
    assertEquals(Place(null, "DE"), placeOf("B", "DE"))
    assertEquals(Place("Berlin", null), placeOf("Berlin", ""))
  }

  @Test
  fun nothingUsableIsNoPlace() {
    assertNull(placeOf(null, null))
    assertNull(placeOf(" ", "DEU"))
  }
}
