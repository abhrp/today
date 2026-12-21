package com.abhrp.today.cache.impl.saved_article

import com.abhrp.today.cache.Database
import com.abhrp.today.common.entities.aritcle.ArticleResponse
import com.abhrp.today.data.store.saved_article.SavedArticleCache
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlin.time.Instant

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

  override suspend fun getAllSavedArticles(): List<ArticleResponse> = withContext(ioDispatcher) {
    query.selectSavedArticles(::mapArticle).executeAsList()
  }

  override suspend fun getSavedArticle(articleId: String): String? = withContext(ioDispatcher) {
    query.selectSavedArticle(articleId).executeAsOneOrNull()
  }

  private fun mapArticle(
    id: String,
    type: String,
    title: String,
    subTitle: String,
    byline: String,
    body: String,
    bodyText: String,
    date: String,
    lastModified: String,
    imageUrl: String,
    publication: String,
    sectionName: String,
    sectionId: String
  ) = ArticleResponse(
    id = id,
    type = type,
    title = title,
    subTitle = subTitle,
    byline = byline,
    body = body,
    bodyText = bodyText,
    date = Instant.parse(date),
    lastModified = Instant.parse(lastModified),
    imageUrl = imageUrl,
    publication  = publication,
    sectionName = sectionName,
    sectionId = sectionId,
  )
}