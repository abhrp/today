package com.abhrp.today.data.store.article

import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.result.Outcome

interface ArticleRemote {
  suspend fun getArticle(id: String): Outcome<Article>

  suspend fun getRelatedStories(id: String): Outcome<List<NewsItem>>
}
