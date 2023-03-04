package com.abhrp.today.domain.repository

import com.abhrp.today.common.entities.aritcle.ArticleResponse

interface SavedArticleRepository {
  suspend fun saveArticle(itemId: String)

  suspend fun getAllSavedArticles(): List<ArticleResponse>

  suspend fun getSavedArticle(itemId: String): String?
}