package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.TopStories
import com.abhrp.today.domain.repository.SettingsRepository
import com.abhrp.today.domain.repository.TopStoriesRepository
import com.abhrp.today.domain.result.Outcome
import kotlinx.coroutines.flow.first

/** The front page of the edition the reader chose. */
class GetTopStoriesUseCase(
  private val repository: TopStoriesRepository,
  private val settings: SettingsRepository,
) {
  suspend operator fun invoke(): Outcome<TopStories> = repository.getTopStories(settings.observeEdition().first())
}
