package com.abhrp.today.data.store.saved_article

import com.abhrp.today.domain.model.SavedArticle
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

interface SavedArticleCache {
  suspend fun saveArticle(articleId: String, savedAt: Instant)

  suspend fun removeArticle(articleId: String)

  fun observeSavedArticles(): Flow<List<SavedArticle>>

  fun observeIsSaved(articleId: String): Flow<Boolean>
}
