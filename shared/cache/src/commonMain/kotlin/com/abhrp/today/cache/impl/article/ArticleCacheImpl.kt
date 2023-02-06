package com.abhrp.today.cache.impl.article

import com.abhrp.today.cache.Database
import com.abhrp.today.common.entities.news_feed.NewsItem
import com.abhrp.today.data.store.article.ArticleCache
import kotlinx.datetime.Instant

class ArticleCacheImpl(database: Database) : ArticleCache {
  private val query = database.dbQuery

  override suspend fun getNewsItem(itemId: String): NewsItem {
    return query.selectNewsItem(itemId = itemId, mapper = ::mapNewsItem).executeAsOne()
  }

  private fun mapNewsItem(
    itemId: String,
    id: String,
    type: String,
    title: String,
    url: String,
    date: String,
    imageUrl: String,
    sectionName: String,
    pageNo: Int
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
}