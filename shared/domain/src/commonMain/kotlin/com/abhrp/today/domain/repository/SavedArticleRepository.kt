package com.abhrp.today.domain.repository

import com.abhrp.today.common.entities.aritcle.ArticleResponse

interface SavedArticleRepository {
  /** Bookmarks the article with this id (ArticleResponse.id / NewsItem.id, not NewsItem.itemId). */
  suspend fun saveArticle(articleId: String)

  /** Saved articles, most recently saved first. */
  suspend fun getAllSavedArticles(): List<ArticleResponse>

  suspend fun getSavedArticle(articleId: String): String?
}