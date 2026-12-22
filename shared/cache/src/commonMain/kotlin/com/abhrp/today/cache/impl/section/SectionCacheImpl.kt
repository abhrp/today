package com.abhrp.today.cache.impl.section

import com.abhrp.today.cache.Database
import com.abhrp.today.data.store.section.CachedSections
import com.abhrp.today.data.store.section.SectionCache
import com.abhrp.today.domain.model.Section
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

class SectionCacheImpl(
  database: Database,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SectionCache {
  private val query = database.dbQuery

  override suspend fun getSections(): CachedSections? = withContext(ioDispatcher) {
    val rows = query.selectSections().executeAsList()
    rows.firstOrNull()?.let { first ->
      CachedSections(
        sections = rows.map { Section(id = it.id, title = it.title) },
        fetchedAt = Instant.fromEpochMilliseconds(first.fetchedAt),
      )
    }
  }

  override suspend fun replaceSections(cached: CachedSections): Unit = withContext(ioDispatcher) {
    query.transaction {
      query.removeAllSections()
      cached.sections.forEach { query.insertSection(it.id, it.title, cached.fetchedAt.toEpochMilliseconds()) }
    }
  }
}
