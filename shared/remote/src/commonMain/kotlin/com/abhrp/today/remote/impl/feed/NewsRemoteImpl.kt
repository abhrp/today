package com.abhrp.today.remote.impl.feed

import com.abhrp.today.data.store.feed.NewsRemote
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.remote.config.NetworkConstants
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.dto.NewsPageDto
import com.abhrp.today.remote.dto.toDomain

class NewsRemoteImpl(private val networkInteractor: NetworkInteractor) : NewsRemote {
  override suspend fun getFeed(query: FeedQuery): Outcome<FeedPage> {
    val result = networkInteractor.executeGET<NewsPageDto>(NetworkConstants.GET_NEWS_API, query.toQueryMap())
    return when (result) {
      is Outcome.Success -> Outcome.Success(result.value.toDomain())
      is Outcome.Failure -> result
    }
  }
}

// LocalDate.toString() is ISO-8601 (yyyy-MM-dd), which is what the API expects.
internal fun FeedQuery.toQueryMap(): Map<String, String> = buildMap {
  put("pageNo", pageNo.toString())
  put("pageSize", pageSize.toString())
  from?.let { put("fromDate", it.toString()) }
  to?.let { put("toDate", it.toString()) }
  sectionId?.let { put("section", it) }
}
