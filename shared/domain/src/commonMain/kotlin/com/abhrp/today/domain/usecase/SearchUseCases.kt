package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.SearchRequest
import com.abhrp.today.domain.repository.SearchRepository
import com.abhrp.today.domain.result.Outcome
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow

class SearchNewsUseCase(private val repository: SearchRepository) {
  suspend operator fun invoke(request: SearchRequest, pageNo: Int): Outcome<FeedPage> =
    repository.search(request, pageNo)
}

class ObserveRecentSearchesUseCase(private val repository: SearchRepository) {
  operator fun invoke(): Flow<List<String>> = repository.observeRecentSearches()
}

class AddRecentSearchUseCase(private val repository: SearchRepository, private val clock: Clock = Clock.System) {
  suspend operator fun invoke(text: String) = repository.addRecentSearch(text, clock.now())
}

class ClearRecentSearchesUseCase(private val repository: SearchRepository) {
  suspend operator fun invoke() = repository.clearRecentSearches()
}
