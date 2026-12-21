package com.abhrp.today.domain.repository

import com.abhrp.today.domain.model.SavedArticle
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

/**
 * Bookmarks, keyed by [com.abhrp.today.domain.model.Article.id] (not a feed itemId). An article
 * can be saved only once it has been loaded, because the saved copy is the cached one: that is
 * what makes saved articles readable offline.
 */
interface SavedArticleRepository {
  /** Saving an article that is already saved keeps its original [savedAt]. */
  suspend fun saveArticle(articleId: String, savedAt: Instant)

  suspend fun removeArticle(articleId: String)

  /** Saved articles, most recently saved first. Emits again whenever bookmarks change. */
  fun observeSavedArticles(): Flow<List<SavedArticle>>

  fun observeIsSaved(articleId: String): Flow<Boolean>
}
