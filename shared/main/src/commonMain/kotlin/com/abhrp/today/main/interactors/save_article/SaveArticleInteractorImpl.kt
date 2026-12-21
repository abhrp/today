package com.abhrp.today.main.interactors.save_article

import com.abhrp.today.domain.usecase.save_article.SaveArticleUseCase

class SaveArticleInteractorImpl(private val saveArticleUseCase: SaveArticleUseCase) : SaveArticleInteractor {
  override suspend fun execute(articleId: String) = saveArticleUseCase.execute(articleId)
}
