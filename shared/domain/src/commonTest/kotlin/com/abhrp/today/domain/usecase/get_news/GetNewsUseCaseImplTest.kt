package com.abhrp.today.domain.usecase.get_news

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.news_feed.NewsRequest
import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.domain.repository.NewsRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext

class GetNewsUseCaseImplTest {

  private class RecordingRepository : NewsRepository {
    var lastRequest: NewsRequest? = null

    override suspend fun getNews(request: NewsRequest): ResultState<NewsResponse> {
      lastRequest = request
      return ResultState.Success(NewsResponse(total = 0, pages = 0, pageSize = 0, currentPage = 1, newsItems = emptyList()))
    }
  }

  private fun fixedClock(iso: String) = object : Clock {
    override fun now(): Instant = Instant.parse(iso)
  }

  private suspend fun requestAt(iso: String, timeZone: TimeZone = TimeZone.UTC): NewsRequest {
    val repository = RecordingRepository()
    GetNewsUseCaseImpl(repository, fixedClock(iso), timeZone).execute(pageNo = 3)
    return requireNotNull(repository.lastRequest)
  }

  @Test
  fun usesCalendarYearAtEndOfDecember() = runTest {
    // Week-year formatting ("YYYY") reported 2027 here for US locales.
    val request = requestAt("2026-12-28T10:00:00Z")
    assertEquals("2026-12-23", request.fromDate)
    assertEquals("2026-12-28", request.toDate)
  }

  @Test
  fun usesCalendarYearAtStartOfJanuary() = runTest {
    // Week-year formatting ("YYYY") reported 2026-01-02 here for ISO-week locales.
    val request = requestAt("2027-01-02T10:00:00Z")
    assertEquals("2026-12-28", request.fromDate)
    assertEquals("2027-01-02", request.toDate)
  }

  @Test
  fun usesDeviceTimeZoneForToday() = runTest {
    // 23:30 UTC on Dec 31 is already Jan 1 in Berlin.
    val request = requestAt("2026-12-31T23:30:00Z", TimeZoneContext.System.get("Europe/Berlin"))
    assertEquals("2026-12-27", request.fromDate)
    assertEquals("2027-01-01", request.toDate)
  }

  @Test
  fun passesPageNumberThrough() = runTest {
    assertEquals(3, requestAt("2026-06-15T00:00:00Z").pageNo)
  }
}
