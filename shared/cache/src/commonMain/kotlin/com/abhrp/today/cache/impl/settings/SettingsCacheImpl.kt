package com.abhrp.today.cache.impl.settings

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.abhrp.today.cache.Database
import com.abhrp.today.data.store.settings.SettingsCache
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext

class SettingsCacheImpl(
  database: Database,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SettingsCache {
  private val query = database.dbQuery

  // The query runs again when any setting changes, hence distinctUntilChanged.
  override fun observe(name: String): Flow<String?> =
    query.selectSetting(name).asFlow().mapToOneOrNull(ioDispatcher).distinctUntilChanged()

  override suspend fun set(values: Map<String, String?>): Unit = withContext(ioDispatcher) {
    query.transaction {
      values.forEach { (name, value) ->
        if (value == null) query.removeSetting(name) else query.insertSetting(name, value)
      }
    }
  }
}
