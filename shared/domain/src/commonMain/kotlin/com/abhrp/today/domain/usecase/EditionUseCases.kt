package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveEditionUseCase(private val settings: SettingsRepository) {
  operator fun invoke(): Flow<Edition> = settings.observeEdition()
}

class SetEditionUseCase(private val settings: SettingsRepository) {
  suspend operator fun invoke(edition: Edition) = settings.setEdition(edition)
}
