package com.abhrp.today.data.repository

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse
import com.abhrp.today.data.store.article.ArticleCache
import com.abhrp.today.data.store.article.ArticleRemote
import com.abhrp.today.domain.repository.ArticleRepository

class ArticleRepositoryImpl(private val articleRemote: ArticleRemote, private val articleCache: ArticleCache): ArticleRepository {
  /**
   * Remote first, so live and updated articles are current; the cached copy is the fallback when
   * the network fails. Repeat fetches of an unchanged article are cheap: the HTTP cache turns
   * them into conditional requests.
   */
  override suspend fun getArticle(id: String): ResultState<ArticleResponse> {
    val remote = articleRemote.getArticle(id)
    val fresh = remote.data
    if (remote is ResultState.Success && fresh != null) {
      articleCache.saveArticle(fresh)
      return remote
    }
    val cached = articleCache.getArticle(id) ?: return remote
    return ResultState.Success(cached)
  }

  override suspend fun getNewsItem(itemId: String) = articleCache.getNewsItem(itemId)

  override suspend fun saveArticle(itemId: String) {
    articleCache.saveArticleOnDevice(itemId)
  }

  override suspend fun getAllSavedArticles(): List<ArticleResponse> =
    articleCache.getAllSavedArticles()

  override suspend fun getSavedArticle(itemId: String) = articleCache.getSavedArticle(itemId)
}
