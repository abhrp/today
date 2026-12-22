package com.abhrp.today.data.store.search

import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.SearchRequest
import com.abhrp.today.domain.result.Outcome

interface SearchRemote {
  suspend fun search(request: SearchRequest, pageNo: Int): Outcome<FeedPage>
}
