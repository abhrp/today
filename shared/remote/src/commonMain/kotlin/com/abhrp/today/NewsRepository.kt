package com.abhrp.today

import com.abhrp.today.model.NewsResponse

interface NewsRepository {
  suspend fun getNews(): NewsResponse
}