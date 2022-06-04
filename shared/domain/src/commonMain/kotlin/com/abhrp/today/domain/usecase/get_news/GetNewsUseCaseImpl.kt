package com.abhrp.today.domain.usecase.get_news

import com.abhrp.today.common.models.NewsResponse
import com.abhrp.today.common.models.ResultState
import com.abhrp.today.domain.repository.NewsRepository

class GetNewsUseCaseImpl(private val repository: NewsRepository): GetNewsUseCase {
  override suspend fun getNews(): ResultState<NewsResponse> {
    return repository.getNews()
  }
}