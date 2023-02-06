package com.abhrp.today.data.repository

import com.abhrp.today.data.store.article.ArticleCache
import com.abhrp.today.data.store.article.ArticleRemote
import com.abhrp.today.domain.repository.ArticleRepository

class ArticleRepositoryImpl(private val articleRemote: ArticleRemote, private val articleCache: ArticleCache): ArticleRepository {
  override suspend fun getArticle(id: String) = articleRemote.getArticle(id)

  override suspend fun getNewsItem(itemId: String) = articleCache.getNewsItem(itemId)
}