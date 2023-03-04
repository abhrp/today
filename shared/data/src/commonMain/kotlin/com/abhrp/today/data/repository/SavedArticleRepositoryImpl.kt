package com.abhrp.today.data.repository

import com.abhrp.today.data.store.saved_article.SavedArticleCache
import com.abhrp.today.domain.repository.SavedArticleRepository

class SavedArticleRepositoryImpl(private val savedArticleCache: SavedArticleCache) : SavedArticleRepository {
  override suspend fun saveArticle(itemId: String) = savedArticleCache.saveArticle(itemId)

  override suspend fun getAllSavedArticles() = savedArticleCache.getAllSavedArticles()

  override suspend fun getSavedArticle(itemId: String) = savedArticleCache.getSavedArticle(itemId)
}