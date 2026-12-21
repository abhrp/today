package com.abhrp.today.domain.usecase.get_article

import com.abhrp.today.common.entities.news_feed.NewsItem

interface GetNewsItemFromCacheUseCase {
  suspend fun getNewsItem(itemId: String): NewsItem?
}