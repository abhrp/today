package com.abhrp.today.main.interactors.get_article

import com.abhrp.today.domain.usecase.get_article.GetNewsItemFromCacheUseCase

class GetNewsItemFromCacheInteractorImpl(private val getNewsItemFromCacheUseCase: GetNewsItemFromCacheUseCase) : GetNewsItemFromCacheInteractor {
  override suspend fun getNewsItem(itemId: String) = getNewsItemFromCacheUseCase.getNewsItem(itemId)
}