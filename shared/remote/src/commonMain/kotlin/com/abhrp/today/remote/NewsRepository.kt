package com.abhrp.today.remote

import com.abhrp.today.remote.model.NewsResponse

interface NewsRepository {
  suspend fun getNews(): NewsResponse
}