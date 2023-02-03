package com.abhrp.today.domain.usecase.get_article

import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.repository.NewsRepository

class GetArticleUseCaseImpl(private val articleRepository: ArticleRepository) : GetArticleUseCase {
  override suspend fun execute(id: String) = articleRepository.getArticle(id)
}