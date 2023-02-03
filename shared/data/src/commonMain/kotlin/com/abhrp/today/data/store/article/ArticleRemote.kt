package com.abhrp.today.data.store.article

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse

interface ArticleRemote {
  suspend fun getArticle(id: String): ResultState<ArticleResponse>
}