package com.abhrp.today.domain.usecase.get_news

import com.abhrp.today.common.entities.news_feed.NewsRequest
import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.domain.repository.NewsRepository
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn

class GetNewsUseCaseImpl(
  private val repository: NewsRepository,
  private val clock: Clock = Clock.System,
  private val timeZone: TimeZone = TimeZoneContext.System.currentTimeZone(),
) : GetNewsUseCase {
  override suspend fun execute(pageNo: Int): ResultState<NewsResponse> {
    // LocalDate.toString() is ISO-8601 (yyyy-MM-dd) and locale independent.
    val today = clock.todayIn(timeZone)
    val request = NewsRequest(
      pageNo = pageNo,
      fromDate = today.minus(FEED_WINDOW_DAYS, DateTimeUnit.DAY).toString(),
      toDate = today.toString(),
    )
    return repository.getNews(request)
  }

  private companion object {
    const val FEED_WINDOW_DAYS = 5
  }
}
