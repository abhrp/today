package com.abhrp.today.data.store.section

import com.abhrp.today.domain.model.Section
import com.abhrp.today.domain.result.Outcome

interface SectionRemote {
  suspend fun getSections(): Outcome<List<Section>>
}
