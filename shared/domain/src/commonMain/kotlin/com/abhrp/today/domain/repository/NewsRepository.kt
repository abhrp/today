package com.abhrp.today.domain.repository

import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState

interface NewsRepository {
  suspend fun getNews(): ResultState<NewsResponse>
}