package com.abhrp.today.data.store.saved_article

import com.abhrp.today.domain.model.Article

interface SavedArticleCache {
  suspend fun saveArticle(articleId: String)

  suspend fun getSavedArticles(): List<Article>

  suspend fun isSaved(articleId: String): Boolean
}
