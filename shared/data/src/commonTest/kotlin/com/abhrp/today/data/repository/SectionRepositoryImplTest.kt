package com.abhrp.today.data.repository

import com.abhrp.today.data.store.section.CachedSections
import com.abhrp.today.data.store.section.SectionCache
import com.abhrp.today.data.store.section.SectionRemote
import com.abhrp.today.domain.model.Section
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

class SectionRepositoryImplTest {
  private val old = listOf(Section("science", "Science"))
  private val new = old + Section("sport", "Sport")
  private val fetchedAt = Instant.parse("2026-12-21T10:00:00Z")

  private var stored: CachedSections? = null
  private var answer: Outcome<List<Section>> = Outcome.Success(new)
  private var now = fetchedAt

  private val repository = SectionRepositoryImpl(
    sectionRemote = object : SectionRemote {
      override suspend fun getSections() = answer
    },
    sectionCache = object : SectionCache {
      override suspend fun getSections() = stored
      override suspend fun replaceSections(cached: CachedSections) {
        stored = cached
      }
    },
    clock = object : Clock {
      override fun now() = now
    },
  )

  @Test
  fun freshListIsNotFetchedAgain() = runTest {
    stored = CachedSections(old, fetchedAt)
    now = fetchedAt + 23.hours

    assertEquals(Outcome.Success(old), repository.getSections())
  }

  @Test
  fun dayOldListIsReplaced() = runTest {
    stored = CachedSections(old, fetchedAt)
    now = fetchedAt + 25.hours

    assertEquals(Outcome.Success(new), repository.getSections())
    assertEquals(new, stored?.sections)
    assertEquals(now, stored?.fetchedAt)
  }

  @Test
  fun oldListIsBetterThanAnError() = runTest {
    stored = CachedSections(old, fetchedAt)
    now = fetchedAt + 25.hours
    answer = Outcome.Failure(DomainError.Network)

    assertEquals(Outcome.Success(old), repository.getSections())
  }
}
