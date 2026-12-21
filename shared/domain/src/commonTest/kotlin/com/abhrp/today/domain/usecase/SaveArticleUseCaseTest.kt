package com.abhrp.today.domain.usecase

import com.abhrp.today.domain.model.SavedArticle
import com.abhrp.today.domain.repository.SavedArticleRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest

class SaveArticleUseCaseTest {
  private class RecordingRepository : SavedArticleRepository {
    val saved = mutableListOf<Pair<String, Instant>>()

    override suspend fun saveArticle(articleId: String, savedAt: Instant) {
      saved += articleId to savedAt
    }

    override suspend fun removeArticle(articleId: String) = Unit
    override fun observeSavedArticles(): Flow<List<SavedArticle>> = emptyFlow()
    override fun observeIsSaved(articleId: String): Flow<Boolean> = emptyFlow()
  }

  private val now = Instant.parse("2026-12-21T12:00:00Z")
  private val clock = object : Clock {
    override fun now(): Instant = this@SaveArticleUseCaseTest.now
  }

  @Test
  fun stampsTheSaveWithTheCurrentTime() = runTest {
    val repository = RecordingRepository()

    SaveArticleUseCase(repository, clock)("world/2026/dec/21/story")

    assertEquals(listOf("world/2026/dec/21/story" to now), repository.saved)
  }

  @Test
  fun undoKeepsTheOriginalSaveTime() = runTest {
    val repository = RecordingRepository()
    val original = Instant.parse("2026-12-01T08:00:00Z")

    SaveArticleUseCase(repository, clock)("world/2026/dec/01/story", savedAt = original)

    assertEquals(listOf("world/2026/dec/01/story" to original), repository.saved)
  }
}
