package com.abhrp.today.data.repository

import com.abhrp.today.data.store.feed.NewsCache
import com.abhrp.today.data.store.feed.NewsRemote
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.repository.NewsRepository
import com.abhrp.today.domain.result.Outcome

class NewsRepositoryImpl(
  private val newsRemote: NewsRemote,
  private val newsCache: NewsCache,
) : NewsRepository {
  /**
   * Remote first. Each page is cached under its page number; when the network fails, the cached
   * copy of that page is served instead, so the last feed seen stays readable offline. Only the feed of all sections is cached.
   */
  override suspend fun getFeed(query: FeedQuery): Outcome<FeedPage> {
    val remote = newsRemote.getFeed(query)
    if (query.sectionId != null) return remote
    if (remote is Outcome.Success) {
      val page = remote.value
      if (page.pageNo == 1) {
        newsCache.removeAllNewsItems()
      }
      newsCache.saveAllNewsItem(page.items, pageNo = page.pageNo)
      return remote
    }
    val cached = newsCache.getNewsItems(query.pageNo)
    if (cached.isEmpty()) return remote
    return Outcome.Success(FeedPage(pageNo = query.pageNo, items = cached))
  }
}
