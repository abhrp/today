package com.abhrp.today.main.interactors.get_article_saved_status

interface GetArticleSavedStatusInteractor {
  suspend fun execute(articleId: String): Boolean
}