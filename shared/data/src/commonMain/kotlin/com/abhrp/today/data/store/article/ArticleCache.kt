package com.abhrp.today.data.store.article

import com.abhrp.today.common.entities.aritcle.ArticleResponse
import com.abhrp.today.common.entities.news_feed.NewsItem

interface ArticleCache {
  suspend fun getNewsItem(itemId: String): NewsItem?

  suspend fun saveArticle(articleResponse: ArticleResponse)

  suspend fun getArticle(id: String): ArticleResponse?
}