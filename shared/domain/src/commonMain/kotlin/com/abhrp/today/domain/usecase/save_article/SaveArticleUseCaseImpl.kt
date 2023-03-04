package com.abhrp.today.domain.usecase.save_article

import com.abhrp.today.domain.repository.SavedArticleRepository

class SaveArticleUseCaseImpl(private val savedArticleRepository: SavedArticleRepository) : SaveArticleUseCase {

  override suspend fun execute(itemId: String) = savedArticleRepository.saveArticle(itemId)
}
