package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.repository.NewsRepository
import com.abhrp.today.domain.result.Outcome
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn

/** A page of the feed covering the last [FEED_WINDOW_DAYS] days up to today, in the device time zone. */
class GetNewsUseCase(
  private val repository: NewsRepository,
  private val clock: Clock = Clock.System,
  private val timeZone: TimeZone = TimeZoneContext.System.currentTimeZone(),
) {
  suspend operator fun invoke(pageNo: Int): Outcome<FeedPage> {
    val today = clock.todayIn(timeZone)
    val query = FeedQuery(
      pageNo = pageNo,
      from = today.minus(FEED_WINDOW_DAYS, DateTimeUnit.DAY),
      to = today,
    )
    return repository.getFeed(query)
  }

  private companion object {
    const val FEED_WINDOW_DAYS = 5
  }
}
