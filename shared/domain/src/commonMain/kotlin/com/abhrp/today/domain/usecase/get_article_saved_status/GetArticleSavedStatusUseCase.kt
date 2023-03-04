package com.abhrp.today.domain.usecase.get_article_saved_status

interface GetArticleSavedStatusUseCase {
  suspend fun execute(itemId: String): Boolean
}