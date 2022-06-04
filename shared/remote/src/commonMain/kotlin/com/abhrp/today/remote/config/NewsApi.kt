package com.abhrp.today.remote.config

import com.abhrp.today.common.models.NewsResponse
import com.abhrp.today.common.models.ResultState

internal interface NewsApi {
  suspend fun getAllNews(): ResultState<NewsResponse>
}