package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.Section
import com.abhrp.today.domain.repository.SectionRepository
import com.abhrp.today.domain.result.Outcome

class GetSectionsUseCase(private val repository: SectionRepository) {
  suspend operator fun invoke(): Outcome<List<Section>> = repository.getSections()
}
