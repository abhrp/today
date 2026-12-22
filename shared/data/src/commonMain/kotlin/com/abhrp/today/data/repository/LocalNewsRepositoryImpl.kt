package com.abhrp.today.data.repository

import com.abhrp.today.data.store.local_news.LocalNewsRemote
import com.abhrp.today.domain.model.Place
import com.abhrp.today.domain.repository.LocalNewsRepository

class LocalNewsRepositoryImpl(private val localNewsRemote: LocalNewsRemote) : LocalNewsRepository {
  override suspend fun getLocalNews(place: Place, pageNo: Int, pageSize: Int) =
    localNewsRemote.getLocalNews(place, pageNo, pageSize)
}
