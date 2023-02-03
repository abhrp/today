package com.abhrp.today.main.interactors.get_news

import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.domain.usecase.get_news.GetNewsUseCase

class GetNewsInteractorImpl(private val getNewsUseCase: GetNewsUseCase) :
  GetNewsInteractor {
  override suspend fun execute(pageNo: Int): ResultState<NewsResponse> {
    return getNewsUseCase.execute(pageNo)
  }
}
