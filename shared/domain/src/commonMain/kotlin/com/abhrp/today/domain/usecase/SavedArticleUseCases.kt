package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.SavedArticle
import com.abhrp.today.domain.repository.SavedArticleRepository
import kotlinx.coroutines.flow.Flow
import kotlin.time.Clock
import kotlin.time.Instant

class SaveArticleUseCase(
  private val repository: SavedArticleRepository,
  private val clock: Clock = Clock.System,
) {
  /** Pass [savedAt] only to undo a removal, so the article returns to its old place. */
  suspend operator fun invoke(articleId: String, savedAt: Instant = clock.now()) =
    repository.saveArticle(articleId, savedAt)
}

class RemoveSavedArticleUseCase(private val repository: SavedArticleRepository) {
  suspend operator fun invoke(articleId: String) = repository.removeArticle(articleId)
}

class ObserveSavedArticlesUseCase(private val repository: SavedArticleRepository) {
  operator fun invoke(): Flow<List<SavedArticle>> = repository.observeSavedArticles()
}

class ObserveArticleSavedUseCase(private val repository: SavedArticleRepository) {
  operator fun invoke(articleId: String): Flow<Boolean> = repository.observeIsSaved(articleId)
}
