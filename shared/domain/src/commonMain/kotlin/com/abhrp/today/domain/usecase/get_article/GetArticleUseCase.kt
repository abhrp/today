package com.abhrp.today.domain.usecase.get_article

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse

interface GetArticleUseCase {
  suspend fun execute(id: String): ResultState<ArticleResponse>
}