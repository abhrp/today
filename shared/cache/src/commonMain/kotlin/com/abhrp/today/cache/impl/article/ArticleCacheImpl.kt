package com.abhrp.today.cache.impl.article

import com.abhrp.today.cache.Database
import com.abhrp.today.cache.impl.articleRow
import com.abhrp.today.cache.impl.newsItemRow
import com.abhrp.today.data.store.article.ArticleCache
import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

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
    query.selectNewsItem(itemId = itemId, mapper = ::newsItemRow).executeAsOneOrNull()
  }

  override suspend fun saveArticle(article: Article) {
    withContext(ioDispatcher) {
      query.insertArticle(
        id = article.id,
        type = article.type,
        title = article.title,
        subTitle = article.subtitle,
        byline = article.byline,
        body = article.body,
        bodyText = article.bodyText,
        date = article.publishedAt.toString(),
        lastModified = article.lastModified.toString(),
        imageUrl = article.imageUrl,
        publication = article.publication,
        sectionName = article.sectionName,
        sectionId = article.sectionId,
      )
    }
  }

  override suspend fun getArticle(id: String): Article? = withContext(ioDispatcher) {
    query.selectArticle(id, mapper = ::articleRow).executeAsOneOrNull()
  }
}
