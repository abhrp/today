package com.abhrp.today.cache.impl.saved_article

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.abhrp.today.cache.Database
import com.abhrp.today.cache.impl.savedArticleRow
import com.abhrp.today.data.store.saved_article.SavedArticleCache
import com.abhrp.today.domain.model.SavedArticle
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Instant

/**
 * SQLDelight's execute calls block, so every query runs on [ioDispatcher] rather than on the
 * caller's dispatcher, which for ViewModels is the main thread. The observe functions re-query
 * whenever SAVEDARTICLE or Article changes.
 */
class SavedArticleCacheImpl(
  database: Database,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SavedArticleCache {
  private val query = database.dbQuery

  override suspend fun saveArticle(articleId: String, savedAt: Instant) {
    withContext(ioDispatcher) { query.insertSavedArticle(articleId, savedAt.toEpochMilliseconds()) }
  }

  override suspend fun removeArticle(articleId: String) {
    withContext(ioDispatcher) { query.deleteSavedArticle(articleId) }
  }

  override fun observeSavedArticles(): Flow<List<SavedArticle>> =
    query.selectSavedArticles(::savedArticleRow).asFlow().mapToList(ioDispatcher)

  override fun observeIsSaved(articleId: String): Flow<Boolean> =
    query.countSavedArticle(articleId).asFlow().mapToOne(ioDispatcher)
      .map { it > 0 }
      .distinctUntilChanged()
}
