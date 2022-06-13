package com.abhrp.today.data.repository

import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.data.store.NewsCache
import com.abhrp.today.data.store.NewsRemote
import com.abhrp.today.domain.repository.NewsRepository

class NewsRepositoryImpl(private val newsRemote: NewsRemote, private val newsCache: NewsCache) : NewsRepository {
  override suspend fun getNews(): ResultState<NewsResponse> {
    val response = newsRemote.getNews()
    newsCache.saveAllNewsItem(response.data?.newsItems ?: emptyList())
    return response
  }
}