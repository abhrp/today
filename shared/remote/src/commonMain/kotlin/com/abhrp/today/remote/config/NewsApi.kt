package com.abhrp.today.remote.config

import com.abhrp.today.common.models.NewsResponse

internal interface NewsApi {
  suspend fun getAllNews(): NewsResponse
}