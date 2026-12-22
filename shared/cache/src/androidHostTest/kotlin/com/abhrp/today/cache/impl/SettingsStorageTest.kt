package com.abhrp.today.cache.impl

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.abhrp.today.cache.Database
import com.abhrp.today.cache.TodayDatabase
import com.abhrp.today.cache.impl.settings.SettingsCacheImpl
import com.abhrp.today.data.repository.SettingsRepositoryImpl
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.KnownPlace
import com.abhrp.today.domain.model.LocalNewsChoice
import com.abhrp.today.domain.model.Place
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

/** The settings repository on the real database. */
class SettingsStorageTest {
  private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { TodayDatabase.Schema.create(it) }
  private val settings = SettingsRepositoryImpl(SettingsCacheImpl(Database(driver)))
  private val place = KnownPlace(Place(city = null, countryCode = "DE"), Instant.parse("2026-12-22T09:00:00Z"))

  @AfterTest
  fun tearDown() = driver.close()

  @Test
  fun startsUndecidedAndWithoutPlace() = runTest {
    assertEquals(LocalNewsChoice.UNDECIDED, settings.observeLocalNewsChoice().first())
    assertNull(settings.getLastPlace())
  }

  @Test
  fun editionIsUkUntilAnotherIsChosen() = runTest {
    assertEquals(Edition.UK, settings.observeEdition().first())

    settings.setEdition(Edition.EUROPE)

    assertEquals(Edition.EUROPE, settings.observeEdition().first())
  }

  @Test
  fun turningLocalNewsOffForgetsThePlace() = runTest {
    settings.setLocalNewsChoice(LocalNewsChoice.ON)
    settings.setLastPlace(place)
    assertEquals(place, settings.getLastPlace())

    settings.setLocalNewsChoice(LocalNewsChoice.OFF)

    assertEquals(LocalNewsChoice.OFF, settings.observeLocalNewsChoice().first())
    assertNull(settings.getLastPlace())
  }
}
