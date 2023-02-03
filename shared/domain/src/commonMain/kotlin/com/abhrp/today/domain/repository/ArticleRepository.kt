package com.abhrp.today.domain.repository

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse

interface ArticleRepository {
  suspend fun getArticle(id: String): ResultState<ArticleResponse>
}