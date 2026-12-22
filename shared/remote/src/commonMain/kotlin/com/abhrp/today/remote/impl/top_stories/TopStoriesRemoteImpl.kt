package com.abhrp.today.remote.impl.top_stories

import com.abhrp.today.data.store.top_stories.TopStoriesRemote
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.TopStories
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.result.map
import com.abhrp.today.remote.config.NetworkConstants
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.dto.TopStoriesDto
import com.abhrp.today.remote.dto.toDomain

class TopStoriesRemoteImpl(private val networkInteractor: NetworkInteractor) : TopStoriesRemote {
  override suspend fun getTopStories(edition: Edition): Outcome<TopStories> = networkInteractor
    .executeGET<TopStoriesDto>(NetworkConstants.TOP_STORIES_API, mapOf("edition" to edition.name.lowercase()))
    .map { it.toDomain() }
}
