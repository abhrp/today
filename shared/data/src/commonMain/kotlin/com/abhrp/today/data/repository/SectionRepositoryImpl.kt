package com.abhrp.today.data.repository

import com.abhrp.today.data.store.section.CachedSections
import com.abhrp.today.data.store.section.SectionCache
import com.abhrp.today.data.store.section.SectionRemote
import com.abhrp.today.domain.model.Section
import com.abhrp.today.domain.repository.SectionRepository
import com.abhrp.today.domain.result.Outcome
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

/** Sections hardly ever change, so the cached list is used for a day before asking again. */
class SectionRepositoryImpl(
  private val sectionRemote: SectionRemote,
  private val sectionCache: SectionCache,
  private val clock: Clock = Clock.System,
) : SectionRepository {
  override suspend fun getSections(): Outcome<List<Section>> {
    val cached = sectionCache.getSections()
    val now = clock.now()
    // A date in the future means the device clock was changed; do not trust it.
    if (cached != null && now - cached.fetchedAt in 0.days..MAX_AGE) return Outcome.Success(cached.sections)
    val remote = sectionRemote.getSections()
    if (remote is Outcome.Success) {
      sectionCache.replaceSections(CachedSections(remote.value, fetchedAt = now))
      return remote
    }
    return if (cached != null) Outcome.Success(cached.sections) else remote
  }

  private companion object {
    val MAX_AGE = 1.days
  }
}
