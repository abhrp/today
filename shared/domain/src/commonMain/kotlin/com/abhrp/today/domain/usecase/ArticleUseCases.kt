package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.result.Outcome

class GetArticleUseCase(private val repository: ArticleRepository) {
  suspend operator fun invoke(id: String): Outcome<Article> = repository.getArticle(id)
}

/** Looks up a feed entry in the local cache; null once the feed has been refreshed past it. */
class GetFeedItemUseCase(private val repository: ArticleRepository) {
  suspend operator fun invoke(itemId: String): NewsItem? = repository.getFeedItem(itemId)
}
