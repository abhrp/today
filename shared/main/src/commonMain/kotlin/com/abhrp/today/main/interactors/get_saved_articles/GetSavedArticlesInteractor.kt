package com.abhrp.today.main.interactors.get_saved_articles

import com.abhrp.today.common.entities.aritcle.ArticleResponse

interface GetSavedArticlesInteractor {
  suspend fun execute(): List<ArticleResponse>
}