package com.abhrp.today.domain.usecase.get_news

import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.domain.repository.NewsRepository

class GetNewsUseCaseImpl(private val repository: NewsRepository) : GetNewsUseCase {
  override suspend fun execute(): ResultState<NewsResponse> {
    return repository.getNews()
  }
}