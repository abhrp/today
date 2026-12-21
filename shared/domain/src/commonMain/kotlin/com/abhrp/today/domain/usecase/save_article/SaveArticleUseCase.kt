package com.abhrp.today.domain.usecase.save_article

interface SaveArticleUseCase {
  suspend fun execute(articleId: String)
}