package com.abhrp.today.remote.impl

import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.data.store.NewsRemote
import com.abhrp.today.remote.config.NewsApi

class NewsRemoteImpl(private val newsApi: NewsApi): NewsRemote {
  override suspend fun getNews(): ResultState<NewsResponse> {
    return newsApi.getAllNews()
  }
}