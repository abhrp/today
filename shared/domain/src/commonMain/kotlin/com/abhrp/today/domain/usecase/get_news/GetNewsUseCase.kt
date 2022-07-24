package com.abhrp.today.domain.usecase.get_news

import com.abhrp.today.common.entities.NewsRequest
import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState

interface GetNewsUseCase {
  suspend fun execute(pageNo: Int): ResultState<NewsResponse>
}