package com.abhrp.today.main.interactors.get_news

import com.abhrp.today.common.models.NewsResponse
import com.abhrp.today.common.models.ResultState
import com.abhrp.today.domain.usecase.get_news.GetNewsUseCase

internal class GetNewsInteractorImpl(private val getNewsUseCase: GetNewsUseCase): GetNewsInteractor {
  override suspend fun getNews(): ResultState<NewsResponse> {
    return getNewsUseCase.getNews()
  }
}
