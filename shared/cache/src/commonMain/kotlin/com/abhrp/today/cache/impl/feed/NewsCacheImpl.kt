package com.abhrp.today.cache.impl.feed

import com.abhrp.today.cache.Database
import com.abhrp.today.common.entities.news_feed.NewsItem
import com.abhrp.today.data.store.feed.NewsCache
import kotlin.time.Instant

class NewsCacheImpl(database: Database) : NewsCache {
  private val query = database.dbQuery

  override suspend fun saveAllNewsItem(list: List<NewsItem>) {
    // One transaction: a single fsync instead of one per row, and all-or-nothing.
    query.transaction {
      list.forEach { item ->
        query.insertNewsItem(
          itemId = item.itemId,
          id = item.id,
          type = item.type,
          title = item.title,
          url = item.url,
          date = item.date.toString(),
          imageUrl = item.imageUrl,
          sectionName = item.sectionName,
          pageNo = 1,
        )
      }
    }
  }

  override suspend fun getAllNewsItem(): List<NewsItem> =
    query.selectAllNewsItem(::mapAllNewsItems).executeAsList()

  override suspend fun removeAllNewsItems() {
    query.removeAllNewsItem()
  }

  private fun mapAllNewsItems(
    itemId: String,
    id: String,
    type: String,
    title: String,
    url: String,
    date: String,
    imageUrl: String,
    sectionName: String,
    pageNo: Long
  ): NewsItem {
    return NewsItem(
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
}