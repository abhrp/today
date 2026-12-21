package com.abhrp.today.cache.impl.article

import com.abhrp.today.cache.Database
import com.abhrp.today.common.entities.aritcle.ArticleResponse
import com.abhrp.today.common.entities.news_feed.NewsItem
import com.abhrp.today.data.store.article.ArticleCache
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlin.time.Instant

/**
 * SQLDelight's execute calls block, so every query runs on [ioDispatcher] rather than on the
 * caller's dispatcher, which for ViewModels is the main thread.
 */
class ArticleCacheImpl(
  database: Database,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ArticleCache {
  private val query = database.dbQuery

  override suspend fun getNewsItem(itemId: String): NewsItem? = withContext(ioDispatcher) {
    query.selectNewsItem(itemId = itemId, mapper = ::mapNewsItem).executeAsOneOrNull()
  }

  override suspend fun saveArticle(articleResponse: ArticleResponse) {
    withContext(ioDispatcher) { insertArticle(articleResponse) }
  }

  private fun insertArticle(articleResponse: ArticleResponse) {
    query.insertArticle(
      id = articleResponse.id,
      type = articleResponse.type,
      title = articleResponse.title,
      subTitle = articleResponse.subTitle,
      byline = articleResponse.byline,
      body = articleResponse.body,
      bodyText = articleResponse.bodyText,
      date = articleResponse.date.toString(),
      lastModified = articleResponse.lastModified.toString(),
      imageUrl = articleResponse.imageUrl,
      publication = articleResponse.publication,
      sectionName = articleResponse.sectionName,
      sectionId = articleResponse.sectionId,
    )
  }

  override suspend fun getArticle(id: String): ArticleResponse? = withContext(ioDispatcher) {
    query.selectArticle(id, mapper = ::mapArticle).executeAsOneOrNull()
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
  private fun mapNewsItem(
    itemId: String,
    id: String,
    type: String,
    title: String,
    url: String,
    date: String,
    imageUrl: String,
    sectionName: String,
    pageNo: Long
  ) = NewsItem(
    itemId = itemId,
    id = id,
    type = type,
    title = title,
    url = url,
    date = Instant.parse(date),
    imageUrl = imageUrl,
    sectionName = sectionName,
  )

  override suspend fun saveArticleOnDevice(itemId: String) {
    withContext(ioDispatcher) { query.insertSavedArticle(itemId) }
  }

  override suspend fun getAllSavedArticles(): List<ArticleResponse> {
     val articleIds = withContext(ioDispatcher) { query.selectAllSavedArticle().executeAsList() }
     val articlesList = mutableListOf<Deferred<ArticleResponse?>>()
     coroutineScope {
       for (id in articleIds) {
         val article = async {
           getArticle(id)
         }
         articlesList.add(article)
       }
     }
     return articlesList.awaitAll().filterNotNull()
  }

  override suspend fun getSavedArticle(itemId: String): String? = withContext(ioDispatcher) {
    query.selectSavedArticle(itemId).executeAsOneOrNull()
  }
}
