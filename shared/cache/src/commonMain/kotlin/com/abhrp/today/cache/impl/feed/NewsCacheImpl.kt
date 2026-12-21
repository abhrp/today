package com.abhrp.today.cache.impl.feed

import com.abhrp.today.cache.Database
import com.abhrp.today.cache.impl.newsItemRow
import com.abhrp.today.data.store.feed.NewsCache
import com.abhrp.today.domain.model.NewsItem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/**
 * SQLDelight's execute calls block, so every query runs on [ioDispatcher] rather than on the
 * caller's dispatcher, which for ViewModels and Paging is the main thread.
 */
class NewsCacheImpl(
  database: Database,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : NewsCache {
  private val query = database.dbQuery

  override suspend fun saveAllNewsItem(list: List<NewsItem>, pageNo: Int): Unit = withContext(ioDispatcher) {
    // One transaction: a single fsync instead of one per row, and all-or-nothing.
    query.transaction {
      list.forEach { item ->
        query.insertNewsItem(
          itemId = item.itemId,
          id = item.articleId,
          type = item.type,
          title = item.title,
          url = item.url,
          date = item.publishedAt.toString(),
          imageUrl = item.imageUrl,
          sectionName = item.sectionName,
          pageNo = pageNo.toLong(),
        )
      }
    }
  }

  override suspend fun getNewsItems(pageNo: Int): List<NewsItem> = withContext(ioDispatcher) {
    query.selectNewsItemsByPage(pageNo.toLong(), ::newsItemRow).executeAsList()
  }

  override suspend fun removeAllNewsItems() {
    withContext(ioDispatcher) { query.removeAllNewsItem() }
  }
}
