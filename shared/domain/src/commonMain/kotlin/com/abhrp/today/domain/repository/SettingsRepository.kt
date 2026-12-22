package com.abhrp.today.domain.repository

import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.KnownPlace
import com.abhrp.today.domain.model.LocalNewsChoice
import kotlinx.coroutines.flow.Flow

/** The reader's settings, kept on the device only. */
interface SettingsRepository {
  fun observeEdition(): Flow<Edition>

  suspend fun setEdition(edition: Edition)

  fun observeLocalNewsChoice(): Flow<LocalNewsChoice>

  /** Anything but [LocalNewsChoice.ON] also forgets the last place. */
  suspend fun setLocalNewsChoice(choice: LocalNewsChoice)

  suspend fun getLastPlace(): KnownPlace?

  /** Null forgets it. */
  suspend fun setLastPlace(place: KnownPlace?)
}
