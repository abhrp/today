package com.abhrp.today.main.interactors.get_saved_articles

import com.abhrp.today.domain.usecase.get_saved_articles.GetSavedArticlesUseCase

class GetSavedArticlesInteractorImpl(private val getSavedArticlesUseCase: GetSavedArticlesUseCase): GetSavedArticlesInteractor {
  override suspend fun execute() = getSavedArticlesUseCase.execute()
}