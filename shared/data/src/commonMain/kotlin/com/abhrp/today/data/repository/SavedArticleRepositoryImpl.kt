package com.abhrp.today.data.repository

import com.abhrp.today.data.store.saved_article.SavedArticleCache
import com.abhrp.today.domain.repository.SavedArticleRepository
import kotlin.time.Instant

/** Bookmarks live only on the device, so this is the cache. */
class SavedArticleRepositoryImpl(private val savedArticleCache: SavedArticleCache) : SavedArticleRepository {
  override suspend fun saveArticle(articleId: String, savedAt: Instant) =
    savedArticleCache.saveArticle(articleId, savedAt)

  override suspend fun removeArticle(articleId: String) = savedArticleCache.removeArticle(articleId)

  override fun observeSavedArticles() = savedArticleCache.observeSavedArticles()

  override fun observeIsSaved(articleId: String) = savedArticleCache.observeIsSaved(articleId)
}
