package com.abhrp.today.cache.impl

import com.abhrp.today.cache.Database
import com.abhrp.today.common.entities.NewsItem
import com.abhrp.today.data.store.NewsCache
import kotlinx.datetime.Instant

class NewsCacheImpl(database: Database) : NewsCache {
  private val query = database.dbQuery

  override suspend fun saveAllNewsItem(list: List<NewsItem>) {
    list.forEach { item ->
      query.insertNewsItem(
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

  override suspend fun getAllNewsItem(): List<NewsItem> =
    query.selectAllNewsItem(::mapAllNewsItems).executeAsList()

  private fun mapAllNewsItems(
    id: String,
    type: String,
    title: String,
    url: String,
    date: String,
    imageUrl: String,
    sectionName: String,
    pageNo: Int
  ): NewsItem {
    return NewsItem(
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