package com.abhrp.today.data.store.saved_article

import com.abhrp.today.common.entities.aritcle.ArticleResponse

interface SavedArticleCache {

  suspend fun saveArticle(itemId: String)

  suspend fun getAllSavedArticles(): List<ArticleResponse>

  suspend fun getSavedArticle(itemId: String): String?
}
