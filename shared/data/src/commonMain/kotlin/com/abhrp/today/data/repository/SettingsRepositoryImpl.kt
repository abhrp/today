package com.abhrp.today.data.repository

import com.abhrp.today.data.store.settings.SettingsCache
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.KnownPlace
import com.abhrp.today.domain.model.LocalNewsChoice
import com.abhrp.today.domain.model.Place
import com.abhrp.today.domain.repository.SettingsRepository
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl(private val cache: SettingsCache) : SettingsRepository {
  override fun observeEdition(): Flow<Edition> =
    cache.observe(EDITION).map { stored -> Edition.entries.find { it.name == stored } ?: Edition.UK }

  override suspend fun setEdition(edition: Edition) = cache.set(mapOf(EDITION to edition.name))

  override fun observeLocalNewsChoice(): Flow<LocalNewsChoice> =
    cache.observe(LOCAL_NEWS).map { stored ->
      LocalNewsChoice.entries.find { it.name == stored } ?: LocalNewsChoice.UNDECIDED
    }

  override suspend fun setLocalNewsChoice(choice: LocalNewsChoice) {
    val forgotten = if (choice == LocalNewsChoice.ON) emptyMap() else placeValues(null)
    cache.set(forgotten + (LOCAL_NEWS to choice.name))
  }

  override suspend fun getLastPlace(): KnownPlace? {
    val foundAt = cache.observe(PLACE_FOUND_AT).first()?.toLongOrNull() ?: return null
    val place = Place(city = cache.observe(PLACE_CITY).first(), countryCode = cache.observe(PLACE_COUNTRY).first())
    return KnownPlace(place, Instant.fromEpochMilliseconds(foundAt))
  }

  override suspend fun setLastPlace(place: KnownPlace?) = cache.set(placeValues(place))

  private fun placeValues(known: KnownPlace?) = mapOf(
    PLACE_CITY to known?.place?.city,
    PLACE_COUNTRY to known?.place?.countryCode,
    PLACE_FOUND_AT to known?.foundAt?.toEpochMilliseconds()?.toString(),
  )

  private companion object {
    const val EDITION = "edition"
    const val LOCAL_NEWS = "localNews"
    const val PLACE_CITY = "place.city"
    const val PLACE_COUNTRY = "place.country"
    const val PLACE_FOUND_AT = "place.foundAt"
  }
}
