package com.abhrp.today.data.repository

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse
import com.abhrp.today.data.store.article.ArticleCache
import com.abhrp.today.data.store.article.ArticleRemote
import com.abhrp.today.domain.repository.ArticleRepository

class ArticleRepositoryImpl(private val articleRemote: ArticleRemote, private val articleCache: ArticleCache): ArticleRepository {
  override suspend fun getArticle(id: String): ResultState<ArticleResponse> {
    val articleResponseFromCache = articleCache.getArticle(id)
    if (articleResponseFromCache != null) return ResultState.Success(articleResponseFromCache)
    val articleResponse = articleRemote.getArticle(id)
    val data = articleResponse.data
    if (data != null) {
      articleCache.saveArticle(data)
    }
    return articleResponse
  }

  override suspend fun getNewsItem(itemId: String) = articleCache.getNewsItem(itemId)

  override suspend fun saveArticle(itemId: String) {
    articleCache.saveArticleOnDevice(itemId)
  }

  override suspend fun getAllSavedArticles(): List<ArticleResponse> =
    articleCache.getAllSavedArticles()

  override suspend fun getSavedArticle(itemId: String) = articleCache.getSavedArticle(itemId)
}
