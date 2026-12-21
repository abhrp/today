package com.abhrp.today.domain.repository

import com.abhrp.today.domain.model.Article

interface SavedArticleRepository {
  /** Bookmarks the article with this [Article.id] (not a feed itemId). */
  suspend fun saveArticle(articleId: String)

  /** Saved articles, most recently saved first. */
  suspend fun getSavedArticles(): List<Article>

  suspend fun isSaved(articleId: String): Boolean
}
