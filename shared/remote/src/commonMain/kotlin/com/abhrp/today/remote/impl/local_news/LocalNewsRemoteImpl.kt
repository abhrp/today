package com.abhrp.today.remote.impl.local_news

import com.abhrp.today.data.store.local_news.LocalNewsRemote
import com.abhrp.today.domain.model.LocalNews
import com.abhrp.today.domain.model.Place
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.result.map
import com.abhrp.today.remote.config.NetworkConstants
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.dto.LocalNewsDto
import com.abhrp.today.remote.dto.toDomain

class LocalNewsRemoteImpl(private val networkInteractor: NetworkInteractor) : LocalNewsRemote {
  override suspend fun getLocalNews(place: Place, pageNo: Int, pageSize: Int): Outcome<LocalNews> {
    val query = buildMap {
      place.city?.let { put(NetworkConstants.CITY_PARAM, it) }
      place.countryCode?.let { put(NetworkConstants.COUNTRY_PARAM, it) }
      put("pageNo", pageNo.toString())
      put("pageSize", pageSize.toString())
    }
    return networkInteractor.executeGET<LocalNewsDto>(NetworkConstants.LOCAL_NEWS_API, query).map { it.toDomain() }
  }
}
