package com.abhrp.today.remote.impl

import com.abhrp.today.common.entities.NewsRequest
import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.data.store.NewsRemote
import com.abhrp.today.remote.config.NetworkConstants
import com.abhrp.today.remote.config.NetworkInteractor

class NewsRemoteImpl(private val networkInteractor: NetworkInteractor) : NewsRemote {
  override suspend fun getNews(request: NewsRequest): ResultState<NewsResponse> {
    return networkInteractor.executeGET(NetworkConstants.GET_NEWS_API, request)
  }
}