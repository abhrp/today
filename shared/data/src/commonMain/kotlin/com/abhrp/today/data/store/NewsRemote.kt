package com.abhrp.today.data.store

import com.abhrp.today.common.models.NewsResponse
import com.abhrp.today.common.models.ResultState

interface NewsRemote {
  suspend fun getNews(): ResultState<NewsResponse>
}