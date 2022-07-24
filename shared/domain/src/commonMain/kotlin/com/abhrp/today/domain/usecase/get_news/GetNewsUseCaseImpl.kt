package com.abhrp.today.domain.usecase.get_news

import com.abhrp.today.common.entities.NewsRequest
import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.utils.AppDateFormatter.getPastDateInDays
import com.abhrp.today.domain.repository.NewsRepository

class GetNewsUseCaseImpl(private val repository: NewsRepository) : GetNewsUseCase {
  override suspend fun execute(pageNo: Int): ResultState<NewsResponse> {
    val dateFormat = "YYYY-MM-dd"
    val request = NewsRequest(
      pageNo = pageNo,
      fromDate = getPastDateInDays(0, dateFormat),
      toDate = getPastDateInDays(5, dateFormat),
    )
    return repository.getNews(request)
  }
}