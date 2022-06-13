package com.abhrp.today.data.store

import com.abhrp.today.common.entities.NewsItem

interface NewsCache {
  suspend fun saveAllNewsItem(list: List<NewsItem>)
  suspend fun getAllNewsItem(): List<NewsItem>
}