package com.abhrp.today.domain.usecase.get_news

import com.abhrp.today.common.models.NewsResponse
import com.abhrp.today.common.models.ResultState

interface GetNewsUseCase {
  suspend fun getNews(): ResultState<NewsResponse>
}