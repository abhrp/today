package com.abhrp.today.remote.config

import com.abhrp.today.remote.model.NewsResponse

internal interface NewsApi {
  suspend fun getAllNews(): NewsResponse
}