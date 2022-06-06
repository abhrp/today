package com.abhrp.today.data.store

import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState

interface NewsRemote {
  suspend fun getNews(): ResultState<NewsResponse>
}