package com.abhrp.today.main.interactors.save_article

interface SaveArticleInteractor {
  suspend fun execute(articleId: String)
}