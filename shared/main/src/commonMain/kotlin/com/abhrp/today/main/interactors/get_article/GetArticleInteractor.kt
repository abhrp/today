package com.abhrp.today.main.interactors.get_article

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse

interface GetArticleInteractor {
  suspend fun execute(id: String): ResultState<ArticleResponse>
}