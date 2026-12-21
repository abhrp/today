package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.repository.SavedArticleRepository

class SaveArticleUseCase(private val repository: SavedArticleRepository) {
  suspend operator fun invoke(articleId: String) = repository.saveArticle(articleId)
}

class GetSavedArticlesUseCase(private val repository: SavedArticleRepository) {
  suspend operator fun invoke(): List<Article> = repository.getSavedArticles()
}

class IsArticleSavedUseCase(private val repository: SavedArticleRepository) {
  suspend operator fun invoke(articleId: String): Boolean = repository.isSaved(articleId)
}
