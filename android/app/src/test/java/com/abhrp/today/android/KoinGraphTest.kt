package com.abhrp.today.android

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import app.cash.sqldelight.db.SqlDriver
import com.abhrp.today.android.core.navigation.ArticleRoute
import io.ktor.client.HttpClient
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.datetime.TimeZone
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify

/**
 * Checks the constructors of concrete definitions, chiefly the feature ViewModels, against the
 * whole app graph. verify() cannot see through interface bindings (single<NewsCache> { ... });
 * SharedGraphTest in shared:main covers those by resolving the shared graph for real.
 */
@OptIn(KoinExperimentalAPI::class)
class KoinGraphTest {
  @Test
  fun everyDefinitionCanBeBuilt() {
    module { includes(appModules()) }.verify(
      extraTypes = listOf(
        // Supplied by Android and Navigation at runtime.
        Context::class,
        SavedStateHandle::class,
        ArticleRoute::class,
        // Constructor parameters with defaults, or secondary-constructor inputs.
        Boolean::class,
        Clock::class,
        TimeZone::class,
        CoroutineDispatcher::class,
        HttpClient::class,
        SqlDriver::class,
      ),
    )
  }
}
