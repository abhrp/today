package com.abhrp.today.main.interactors.get_news

import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.domain.usecase.get_news.GetNewsUseCase
import kotlin.coroutines.CoroutineContext

class GetNewsInteractorImpl(private val getNewsUseCase: GetNewsUseCase) :
  GetNewsInteractor {
  override suspend fun execute(pageNo: Int): ResultState<NewsResponse> {
    return getNewsUseCase.execute(pageNo)
  }
}
