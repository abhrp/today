package com.abhrp.today.domain.repository

import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.result.Outcome

interface NewsRepository {
  suspend fun getFeed(query: FeedQuery): Outcome<FeedPage>
}
