package com.abhrp.today.cache.impl.saved_article

import com.abhrp.today.cache.Database
import com.abhrp.today.cache.impl.articleRow
import com.abhrp.today.data.store.saved_article.SavedArticleCache
import com.abhrp.today.domain.model.Article
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/**
 * SQLDelight's execute calls block, so every query runs on [ioDispatcher] rather than on the
 * caller's dispatcher, which for ViewModels is the main thread.
 */
class SavedArticleCacheImpl(
  database: Database,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SavedArticleCache {
  private val query = database.dbQuery

  override suspend fun saveArticle(articleId: String) {
    withContext(ioDispatcher) { query.insertSavedArticle(articleId) }
  }

  override suspend fun getSavedArticles(): List<Article> = withContext(ioDispatcher) {
    query.selectSavedArticles(::articleRow).executeAsList()
  }

  override suspend fun isSaved(articleId: String): Boolean = withContext(ioDispatcher) {
    query.selectSavedArticle(articleId).executeAsOneOrNull() != null
  }
}
