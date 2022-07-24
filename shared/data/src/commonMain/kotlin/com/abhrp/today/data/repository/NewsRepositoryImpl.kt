package com.abhrp.today.data.repository

import com.abhrp.today.common.entities.NewsRequest
import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.data.store.NewsCache
import com.abhrp.today.data.store.NewsRemote
import com.abhrp.today.domain.repository.NewsRepository

class NewsRepositoryImpl(private val newsRemote: NewsRemote) : NewsRepository {
  override suspend fun getNews(request: NewsRequest): ResultState<NewsResponse> {
    return newsRemote.getNews(request)
  }
}