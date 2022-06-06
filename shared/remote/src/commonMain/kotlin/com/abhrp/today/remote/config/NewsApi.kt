package com.abhrp.today.remote.config

import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState

interface NewsApi {
  suspend fun getAllNews(): ResultState<NewsResponse>
}