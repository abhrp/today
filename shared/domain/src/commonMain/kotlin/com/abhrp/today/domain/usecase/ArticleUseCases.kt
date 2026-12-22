package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.result.map

class GetArticleUseCase(private val repository: ArticleRepository) {
  suspend operator fun invoke(id: String): Outcome<Article> = repository.getArticle(id)
}

/** At most [MAX_STORIES] stories to read after the article, never the article itself. */
class GetRelatedStoriesUseCase(private val repository: ArticleRepository) {
  suspend operator fun invoke(articleId: String): Outcome<List<NewsItem>> =
    repository.getRelatedStories(articleId).map { stories ->
      stories.filter { it.articleId != articleId }.take(MAX_STORIES)
    }

  private companion object {
    const val MAX_STORIES = 5
  }
}

/** Looks up a feed entry in the local cache; null once the feed has been refreshed past it. */
class GetFeedItemUseCase(private val repository: ArticleRepository) {
  suspend operator fun invoke(itemId: String): NewsItem? = repository.getFeedItem(itemId)
}
