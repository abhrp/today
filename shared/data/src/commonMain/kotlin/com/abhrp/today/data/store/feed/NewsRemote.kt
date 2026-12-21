package com.abhrp.today.data.store.feed

import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.result.Outcome

interface NewsRemote {
  suspend fun getFeed(query: FeedQuery): Outcome<FeedPage>
}
