package com.abhrp.today.main.interactors.get_news

import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.domain.usecase.get_news.GetNewsUseCase

internal class GetNewsInteractorImpl(private val getNewsUseCase: GetNewsUseCase) :
  GetNewsInteractor {
  override suspend fun execute(): ResultState<NewsResponse> {
    return getNewsUseCase.execute()
  }
}
