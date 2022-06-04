package com.abhrp.today.data.repository

import com.abhrp.today.common.models.NewsResponse
import com.abhrp.today.common.models.ResultState
import com.abhrp.today.data.store.NewsRemote
import com.abhrp.today.domain.repository.NewsRepository

class NewsRepositoryImpl(private val newsRemote: NewsRemote): NewsRepository {
  override suspend fun getNews(): ResultState<NewsResponse> {
    return newsRemote.getNews()
  }
}