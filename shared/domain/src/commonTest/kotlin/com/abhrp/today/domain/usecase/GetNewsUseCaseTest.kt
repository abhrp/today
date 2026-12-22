package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.repository.NewsRepository
import com.abhrp.today.domain.result.Outcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext

class GetNewsUseCaseTest {
  private class RecordingRepository : NewsRepository {
    var lastQuery: FeedQuery? = null

    override suspend fun getFeed(query: FeedQuery): Outcome<FeedPage> {
      lastQuery = query
      return Outcome.Success(FeedPage(pageNo = query.pageNo, items = emptyList()))
    }
  }

  private fun fixedClock(iso: String) = object : Clock {
    override fun now(): Instant = Instant.parse(iso)
  }

  private suspend fun queryAt(iso: String, timeZone: TimeZone = TimeZone.UTC): FeedQuery {
    val repository = RecordingRepository()
    GetNewsUseCase(repository, fixedClock(iso), timeZone)(pageNo = 3)
    return requireNotNull(repository.lastQuery)
  }

  @Test
  fun usesCalendarYearAtEndOfDecember() = runTest {
    // Week-year formatting ("YYYY") reported 2027 here for US locales.
    val query = queryAt("2026-12-28T10:00:00Z")
    assertEquals(LocalDate(2026, 12, 23), query.from)
    assertEquals(LocalDate(2026, 12, 28), query.to)
  }

  @Test
  fun usesCalendarYearAtStartOfJanuary() = runTest {
    // Week-year formatting ("YYYY") reported 2026-01-02 here for ISO-week locales.
    val query = queryAt("2027-01-02T10:00:00Z")
    assertEquals(LocalDate(2026, 12, 28), query.from)
    assertEquals(LocalDate(2027, 1, 2), query.to)
  }

  @Test
  fun usesDeviceTimeZoneForToday() = runTest {
    // 23:30 UTC on Dec 31 is already Jan 1 in Berlin.
    val query = queryAt("2026-12-31T23:30:00Z", TimeZoneContext.System.get("Europe/Berlin"))
    assertEquals(LocalDate(2026, 12, 27), query.from)
    assertEquals(LocalDate(2027, 1, 1), query.to)
  }

  @Test
  fun passesPageNumberThrough() = runTest {
    assertEquals(3, queryAt("2026-06-15T00:00:00Z").pageNo)
  }

  @Test
  fun sectionIsNotLimitedToRecentDays() = runTest {
    val repository = RecordingRepository()

    GetNewsUseCase(repository)(pageNo = 2, sectionId = "science")

    assertEquals(FeedQuery(pageNo = 2, sectionId = "science"), repository.lastQuery)
  }
}
