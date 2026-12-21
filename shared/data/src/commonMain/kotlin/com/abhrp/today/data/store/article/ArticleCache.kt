package com.abhrp.today.data.store.article

import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem

interface ArticleCache {
  suspend fun getNewsItem(itemId: String): NewsItem?

  suspend fun saveArticle(article: Article)

  suspend fun getArticle(id: String): Article?
}
