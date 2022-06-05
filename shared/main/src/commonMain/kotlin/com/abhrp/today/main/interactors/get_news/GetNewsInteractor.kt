package com.abhrp.today.main.interactors.get_news

import com.abhrp.today.common.models.NewsResponse
import com.abhrp.today.common.models.ResultState

interface GetNewsInteractor {
  suspend fun getNews(): ResultState<NewsResponse>
}