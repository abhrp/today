package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.location.PlaceFinder
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.KnownPlace
import com.abhrp.today.domain.model.LocalNews
import com.abhrp.today.domain.model.LocalNewsChoice
import com.abhrp.today.domain.model.Place
import com.abhrp.today.domain.model.PlaceMatch
import com.abhrp.today.domain.repository.LocalNewsRepository
import com.abhrp.today.domain.repository.SettingsRepository
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest

class GetLocalNewsUseCaseTest {
  private val berlin = Place("Berlin", "DE")
  private val paris = Place("Paris", "FR")
  private var now = Instant.parse("2026-12-22T09:00:00Z")

  private val asked = mutableListOf<Place>()
  private val repository = object : LocalNewsRepository {
    override suspend fun getLocalNews(place: Place, pageNo: Int, pageSize: Int): Outcome<LocalNews> {
      asked += place
      return Outcome.Success(LocalNews("", PlaceMatch.CITY, FeedPage(pageNo, emptyList())))
    }
  }

  private val settings = object : SettingsRepository {
    val choice = MutableStateFlow(LocalNewsChoice.ON)
    var known: KnownPlace? = null
    override fun observeEdition() = error("not used")
    override suspend fun setEdition(edition: Edition) = error("not used")
    override fun observeLocalNewsChoice() = choice
    override suspend fun setLocalNewsChoice(choice: LocalNewsChoice) = error("not used")
    override suspend fun getLastPlace() = known
    override suspend fun setLastPlace(place: KnownPlace?) {
      known = place
    }
  }

  private val finder = object : PlaceFinder {
    override var isAllowed = true
    var find: () -> Place? = { berlin }
    override suspend fun findPlace() = find()
  }

  private val getLocalNews = GetLocalNewsUseCase(
    repository,
    settings,
    finder,
    object : Clock {
      override fun now() = now
    },
  )

  @Test
  fun placeIsReusedForAnHourThenLookedUpAgain() = runTest {
    getLocalNews(pageNo = 1)
    finder.find = { paris }
    now += 59.minutes
    getLocalNews(pageNo = 1)
    now += 2.minutes
    getLocalNews(pageNo = 1)

    assertEquals(listOf(berlin, berlin, paris), asked)
  }

  @Test
  fun laterPagesStayWithThePlaceTheListStartedWith() = runTest {
    getLocalNews(pageNo = 1)
    finder.find = { paris }
    now += 90.minutes
    getLocalNews(pageNo = 2)

    assertEquals(listOf(berlin, berlin), asked)
  }

  @Test
  fun oldPlaceIsBetterThanNoneWhenLookingUpFails() = runTest {
    getLocalNews(pageNo = 1)
    finder.find = { null }
    now += 90.minutes
    getLocalNews(pageNo = 1)

    assertEquals(listOf(berlin, berlin), asked)
  }

  @Test
  fun takingThePermissionBackForgetsThePlace() = runTest {
    getLocalNews(pageNo = 1)
    finder.isAllowed = false

    assertEquals(Outcome.Failure(DomainError.NotFound), getLocalNews(pageNo = 1))
    assertNull(settings.known)
    assertEquals(1, asked.size)
  }

  @Test
  fun turningItOffWhileLookingUpStoresAndSendsNothing() = runTest {
    finder.find = {
      settings.choice.value = LocalNewsChoice.OFF
      berlin
    }

    assertEquals(Outcome.Failure(DomainError.NotFound), getLocalNews(pageNo = 1))
    assertNull(settings.known)
    assertEquals(emptyList(), asked)
  }
}
