package com.abhrp.today.remote

import com.abhrp.today.common.models.NewsResponse

interface NewsRepository {
  suspend fun getNews(): NewsResponse
}