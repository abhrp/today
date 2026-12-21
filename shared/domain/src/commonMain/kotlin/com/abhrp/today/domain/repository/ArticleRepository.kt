package com.abhrp.today.domain.repository

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse
import com.abhrp.today.common.entities.news_feed.NewsItem

interface ArticleRepository {
  suspend fun getArticle(id: String): ResultState<ArticleResponse>

  suspend fun getNewsItem(itemId: String): NewsItem?

  suspend fun saveArticle(itemId: String)

  suspend fun getAllSavedArticles(): List<ArticleResponse>

  suspend fun getSavedArticle(itemId: String): String?
}