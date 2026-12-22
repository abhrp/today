package com.abhrp.today.data.store.settings

import kotlinx.coroutines.flow.Flow

/** Named text values. [com.abhrp.today.data.repository.SettingsRepositoryImpl] gives them meaning. */
interface SettingsCache {
  /** Emits null while there is no value. */
  fun observe(name: String): Flow<String?>

  /** Writes all [values] together; null removes one. */
  suspend fun set(values: Map<String, String?>)
}
