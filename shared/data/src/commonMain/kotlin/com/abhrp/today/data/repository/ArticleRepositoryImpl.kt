package com.abhrp.today.data.repository

import com.abhrp.today.data.store.article.ArticleCache
import com.abhrp.today.data.store.article.ArticleRemote
import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.result.Outcome

class ArticleRepositoryImpl(
  private val articleRemote: ArticleRemote,
  private val articleCache: ArticleCache,
) : ArticleRepository {
  /**
   * Remote first, so live and updated articles are current; the cached copy is the fallback when
   * the network fails. Repeat fetches of an unchanged article are cheap: the HTTP cache turns
   * them into conditional requests.
   */
  override suspend fun getArticle(id: String): Outcome<Article> {
    val remote = articleRemote.getArticle(id)
    if (remote is Outcome.Success) {
      articleCache.saveArticle(remote.value)
      return remote
    }
    val cached = articleCache.getArticle(id) ?: return remote
    return Outcome.Success(cached)
  }

  override suspend fun getRelatedStories(id: String) = articleRemote.getRelatedStories(id)

  override suspend fun getFeedItem(itemId: String) = articleCache.getNewsItem(itemId)
}
