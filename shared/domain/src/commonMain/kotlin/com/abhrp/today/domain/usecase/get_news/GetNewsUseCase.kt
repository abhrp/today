package com.abhrp.today.domain.usecase.get_news

import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.common.entities.ResultState

interface GetNewsUseCase {
  suspend fun execute(pageNo: Int): ResultState<NewsResponse>
}