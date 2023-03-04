package com.abhrp.today.domain.usecase.get_saved_articles

import com.abhrp.today.common.entities.aritcle.ArticleResponse

interface GetSavedArticlesUseCase {
  suspend fun execute(): List<ArticleResponse>
}