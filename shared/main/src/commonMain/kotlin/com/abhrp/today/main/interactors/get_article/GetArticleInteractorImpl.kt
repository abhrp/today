package com.abhrp.today.main.interactors.get_article

import com.abhrp.today.domain.usecase.get_article.GetArticleUseCase

class GetArticleInteractorImpl(private val getArticleUseCase: GetArticleUseCase) : GetArticleInteractor {
  override suspend fun execute(id: String) = getArticleUseCase.execute(id)
}