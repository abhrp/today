package com.abhrp.today.domain.repository

import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.TopStories
import com.abhrp.today.domain.result.Outcome

interface TopStoriesRepository {
  suspend fun getTopStories(edition: Edition): Outcome<TopStories>
}
