package com.abhrp.today.main.interactors.get_article_saved_status

import com.abhrp.today.domain.usecase.get_article_saved_status.GetArticleSavedStatusUseCase

class GetArticleSavedStatusInteractorImpl(private val getArticleSavedStatusUseCase: GetArticleSavedStatusUseCase) : GetArticleSavedStatusInteractor {
  override suspend fun execute(articleId: String) = getArticleSavedStatusUseCase.execute(articleId)
}