package com.abhrp.today.domain.usecase.get_article_saved_status

import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.repository.SavedArticleRepository

class GetArticleSavedStatusUseCaseImpl(private val savedArticleRepository: SavedArticleRepository) : GetArticleSavedStatusUseCase {
  override suspend fun execute(articleId: String) = savedArticleRepository.getSavedArticle(articleId) != null
}