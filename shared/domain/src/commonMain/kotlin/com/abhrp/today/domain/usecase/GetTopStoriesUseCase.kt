package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.TopStories
import com.abhrp.today.domain.repository.TopStoriesRepository
import com.abhrp.today.domain.result.Outcome

class GetTopStoriesUseCase(private val repository: TopStoriesRepository) {
  suspend operator fun invoke(edition: Edition = Edition.UK): Outcome<TopStories> = repository.getTopStories(edition)
}
