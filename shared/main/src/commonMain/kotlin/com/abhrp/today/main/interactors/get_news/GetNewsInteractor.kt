package com.abhrp.today.main.interactors.get_news

import com.abhrp.today.common.entities.NewsResponse
import com.abhrp.today.common.entities.ResultState

interface GetNewsInteractor {
  suspend fun execute(): ResultState<NewsResponse>
}