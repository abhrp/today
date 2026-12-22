package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.location.PlaceFinder
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.model.KnownPlace
import com.abhrp.today.domain.model.LocalNews
import com.abhrp.today.domain.model.LocalNewsChoice
import com.abhrp.today.domain.model.Place
import com.abhrp.today.domain.repository.LocalNewsRepository
import com.abhrp.today.domain.repository.SettingsRepository
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Stories about where the reader is. Fails with [DomainError.NotFound] when they have not turned
 * local news on or the place is unknown.
 */
class GetLocalNewsUseCase(
  private val repository: LocalNewsRepository,
  private val settings: SettingsRepository,
  private val placeFinder: PlaceFinder,
  private val clock: Clock = Clock.System,
) {
  suspend operator fun invoke(pageNo: Int, pageSize: Int = FeedQuery.DEFAULT_PAGE_SIZE): Outcome<LocalNews> {
    val place = currentPlace(isFirstPage = pageNo == 1) ?: return Outcome.Failure(DomainError.NotFound)
    return repository.getLocalNews(place, pageNo, pageSize)
  }

  private suspend fun currentPlace(isFirstPage: Boolean): Place? {
    if (!isOn()) return null
    if (!placeFinder.isAllowed) {
      // Permission was taken back in the system settings: do not go on using the old place.
      settings.setLastPlace(null)
      return null
    }
    val last = settings.getLastPlace()
    // Later pages belong to the same list, so they stay with the place it started with.
    if (last != null && (!isFirstPage || last.isRecent())) return last.place
    val found = placeFinder.findPlace() ?: return last?.place
    // Looking up takes a while; the reader may have turned local news off meanwhile.
    if (!isOn()) return null
    settings.setLastPlace(KnownPlace(found, clock.now()))
    return found
  }

  private suspend fun isOn() = settings.observeLocalNewsChoice().first() == LocalNewsChoice.ON

  // A date in the future means the device clock was changed.
  private fun KnownPlace.isRecent() = clock.now() - foundAt in 0.seconds..MAX_AGE

  private companion object {
    val MAX_AGE = 1.hours
  }
}

class ObserveLocalNewsChoiceUseCase(private val settings: SettingsRepository) {
  operator fun invoke(): Flow<LocalNewsChoice> = settings.observeLocalNewsChoice()
}

class SetLocalNewsChoiceUseCase(private val settings: SettingsRepository) {
  suspend operator fun invoke(choice: LocalNewsChoice) = settings.setLocalNewsChoice(choice)
}
