package com.abhrp.today.domain.repository

import com.abhrp.today.common.models.NewsResponse
import com.abhrp.today.common.models.ResultState

interface NewsRepository {
  suspend fun getNews(): ResultState<NewsResponse>
}