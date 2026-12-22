package com.abhrp.today.data.store.section

import com.abhrp.today.domain.model.Section
import kotlin.time.Instant

class CachedSections(val sections: List<Section>, val fetchedAt: Instant)

interface SectionCache {
  /** In the order they were given to [replaceSections]; null when nothing is cached. */
  suspend fun getSections(): CachedSections?

  suspend fun replaceSections(cached: CachedSections)
}
