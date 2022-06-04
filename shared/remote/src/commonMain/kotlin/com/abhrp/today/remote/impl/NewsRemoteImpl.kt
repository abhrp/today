package com.abhrp.today.remote.impl

import com.abhrp.today.common.models.NewsResponse
import com.abhrp.today.common.models.ResultState
import com.abhrp.today.data.store.NewsRemote
import com.abhrp.today.remote.config.NewsApi

internal class NewsRemoteImpl(private val newsApi: NewsApi): NewsRemote {
  override suspend fun getNews(): ResultState<NewsResponse> {
    return newsApi.getAllNews()
  }
}