package com.abhrp.today.data.store.local_news

import com.abhrp.today.domain.model.LocalNews
import com.abhrp.today.domain.model.Place
import com.abhrp.today.domain.result.Outcome

interface LocalNewsRemote {
  suspend fun getLocalNews(place: Place, pageNo: Int, pageSize: Int): Outcome<LocalNews>
}
