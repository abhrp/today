package com.abhrp.today.data.store.article

import com.abhrp.today.common.entities.aritcle.ArticleResponse

interface ArticleCache {
  suspend fun saveArticle(articleResponse: ArticleResponse)
  suspend fun getArticle(id: String): ArticleResponse
}