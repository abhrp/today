package com.abhrp.today.remote.impl.article

import com.abhrp.today.data.store.article.ArticleRemote
import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.result.map
import com.abhrp.today.remote.config.NetworkConstants
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.dto.ArticleDto
import com.abhrp.today.remote.dto.StoriesDto
import com.abhrp.today.remote.dto.toDomain
import com.abhrp.today.remote.dto.toStories

class ArticleRemoteImpl(private val networkInteractor: NetworkInteractor) : ArticleRemote {
  override suspend fun getArticle(id: String): Outcome<Article> {
    if (id.isBlank()) return Outcome.Failure(DomainError.NotFound)
    return when (val result = networkInteractor.executeGET<ArticleDto>(NetworkConstants.GET_ARTICLE_API + id)) {
      is Outcome.Success -> Outcome.Success(result.value.toDomain())
      is Outcome.Failure -> result
    }
  }

  override suspend fun getRelatedStories(id: String): Outcome<List<NewsItem>> {
    if (id.isBlank()) return Outcome.Failure(DomainError.NotFound)
    return networkInteractor.executeGET<StoriesDto>(NetworkConstants.GET_RELATED_API + id).map { it.items.toStories() }
  }
}
