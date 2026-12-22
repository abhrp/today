package com.abhrp.today.data.repository

import com.abhrp.today.data.store.top_stories.TopStoriesRemote
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.repository.TopStoriesRepository

class TopStoriesRepositoryImpl(private val topStoriesRemote: TopStoriesRemote) : TopStoriesRepository {
  override suspend fun getTopStories(edition: Edition) = topStoriesRemote.getTopStories(edition)
}
