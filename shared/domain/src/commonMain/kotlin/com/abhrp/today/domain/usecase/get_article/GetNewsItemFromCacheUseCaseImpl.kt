package com.abhrp.today.domain.usecase.get_article

import com.abhrp.today.domain.repository.ArticleRepository

class GetNewsItemFromCacheUseCaseImpl(private val articleRepository: ArticleRepository) : GetNewsItemFromCacheUseCase {
  override suspend fun getNewsItem(itemId: String) = articleRepository.getNewsItem(itemId)
}