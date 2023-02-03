package com.abhrp.today.remote.impl.feed

import com.abhrp.today.common.entities.news_feed.NewsRequest
import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.data.store.feed.NewsRemote
import com.abhrp.today.remote.config.NetworkConstants
import com.abhrp.today.remote.config.NetworkInteractor

class NewsRemoteImpl(private val networkInteractor: NetworkInteractor) : NewsRemote {
  override suspend fun getNews(request: NewsRequest): ResultState<NewsResponse> {
    return networkInteractor.executeGET(NetworkConstants.GET_NEWS_API, request)
  }
}