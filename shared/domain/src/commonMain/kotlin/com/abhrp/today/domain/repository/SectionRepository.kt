package com.abhrp.today.domain.repository

import com.abhrp.today.domain.model.Section
import com.abhrp.today.domain.result.Outcome

interface SectionRepository {
  suspend fun getSections(): Outcome<List<Section>>
}
