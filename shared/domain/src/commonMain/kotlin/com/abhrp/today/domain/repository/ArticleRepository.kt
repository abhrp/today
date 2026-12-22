package com.abhrp.today.domain.repository

import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.result.Outcome

interface ArticleRepository {
  suspend fun getArticle(id: String): Outcome<Article>

  /** Stories the publisher considers related to the article [id]; may be empty. */
  suspend fun getRelatedStories(id: String): Outcome<List<NewsItem>>

  /** The feed entry with this [NewsItem.itemId] from the local feed cache, if still there. */
  suspend fun getFeedItem(itemId: String): NewsItem?
}
