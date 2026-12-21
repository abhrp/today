package com.abhrp.today.main.interactors.get_article

import com.abhrp.today.common.entities.news_feed.NewsItem

interface GetNewsItemFromCacheInteractor {
  suspend fun getNewsItem(itemId: String): NewsItem?
}