package com.abhrp.today.config

import com.abhrp.today.model.NewsResponse

interface NewsApi {
  suspend fun getAllNews(): NewsResponse
}