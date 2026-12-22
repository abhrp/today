package com.abhrp.today.remote.impl.search

import com.abhrp.today.data.store.search.SearchRemote
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.model.SearchRequest
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.result.map
import com.abhrp.today.remote.config.NetworkConstants
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.dto.NewsPageDto
import com.abhrp.today.remote.dto.toDomain

class SearchRemoteImpl(private val networkInteractor: NetworkInteractor) : SearchRemote {
  override suspend fun search(request: SearchRequest, pageNo: Int): Outcome<FeedPage> {
    val query = buildMap {
      put(NetworkConstants.SEARCH_TEXT_PARAM, request.text)
      put("orderBy", request.order.name.lowercase())
      put("pageNo", pageNo.toString())
      put("pageSize", FeedQuery.DEFAULT_PAGE_SIZE.toString())
      request.sectionId?.let { put("section", it) }
    }
    return networkInteractor.executeGET<NewsPageDto>(NetworkConstants.SEARCH_API, query).map { it.toDomain() }
  }
}
