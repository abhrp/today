package com.abhrp.today.main.interactors.get_news

import com.abhrp.today.common.entities.news_feed.NewsResponse
import com.abhrp.today.common.entities.ResultState

interface GetNewsInteractor {
  suspend fun execute(pageNo: Int): ResultState<NewsResponse>
}