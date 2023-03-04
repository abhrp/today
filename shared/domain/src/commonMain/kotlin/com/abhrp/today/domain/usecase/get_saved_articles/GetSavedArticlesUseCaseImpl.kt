package com.abhrp.today.domain.usecase.get_saved_articles

import com.abhrp.today.domain.repository.SavedArticleRepository

class GetSavedArticlesUseCaseImpl(private val savedArticleRepository: SavedArticleRepository) : GetSavedArticlesUseCase {
  override suspend fun execute() = savedArticleRepository.getAllSavedArticles()
}