package com.abhrp.today.data.store.top_stories

import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.TopStories
import com.abhrp.today.domain.result.Outcome

interface TopStoriesRemote {
  suspend fun getTopStories(edition: Edition): Outcome<TopStories>
}
