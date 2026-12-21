package com.abhrp.today.main.di

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.abhrp.today.cache.Database
import com.abhrp.today.cache.TodayDatabase
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetArticleUseCase
import com.abhrp.today.domain.usecase.GetFeedItemUseCase
import com.abhrp.today.domain.usecase.GetNewsUseCase
import com.abhrp.today.domain.usecase.ObserveArticleSavedUseCase
import com.abhrp.today.domain.usecase.ObserveSavedArticlesUseCase
import com.abhrp.today.domain.usecase.RemoveSavedArticleUseCase
import com.abhrp.today.domain.usecase.SaveArticleUseCase
import com.abhrp.today.main.api.AppError
import com.abhrp.today.main.api.ArticleReader
import com.abhrp.today.main.api.ErrorKind
import com.abhrp.today.main.api.FeedSource
import com.abhrp.today.main.api.Links
import com.abhrp.today.main.api.SavedArticles
import com.abhrp.today.main.api.apiModule
import com.abhrp.today.remote.config.NetworkInteractor
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import org.koin.dsl.module

/**
 * Koin resolves at runtime, so a missing binding would only show up as a crash on the screen
 * that needs it. This builds every use case from the real shared graph; only the pieces that
 * need a device (SQLite file, HTTP engine, Android Context) are replaced.
 */
class SharedGraphTest {
  private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { TodayDatabase.Schema.create(it) }

  private val deviceFree = module {
    single { Database(driver) }
    single {
      val engine = MockEngine { respond("", HttpStatusCode.ServiceUnavailable) }
      // expectSuccess as in ApiConfig, so error statuses arrive as ResponseException.
      NetworkInteractor(HttpClient(engine) { expectSuccess = true })
    }
  }

  private val koin = koinApplication {
    allowOverride(true)
    modules(sharedModules() + apiModule() + deviceFree)
  }.koin

  @AfterTest
  fun tearDown() = driver.close()

  @Test
  fun everyUseCaseResolves() {
    koin.get<GetNewsUseCase>()
    koin.get<GetArticleUseCase>()
    koin.get<GetFeedItemUseCase>()
    koin.get<SaveArticleUseCase>()
    koin.get<RemoveSavedArticleUseCase>()
    koin.get<ObserveSavedArticlesUseCase>()
    koin.get<ObserveArticleSavedUseCase>()
  }

  @Test
  fun useCasesRunThroughRepositoriesStoresAndCache() = runTest {
    // Server down and nothing cached: the error travels up unchanged.
    assertEquals(Outcome.Failure(DomainError.Http(503)), koin.get<GetNewsUseCase>()(pageNo = 1))
    assertEquals(emptyList(), koin.get<ObserveSavedArticlesUseCase>()().first())
    assertEquals(false, koin.get<ObserveArticleSavedUseCase>()("world/2026/dec/21/story").first())
  }

  @Test
  fun iosFacadesResolveAndReportTypedErrors() = runTest {
    koin.get<ArticleReader>()
    koin.get<SavedArticles>()
    koin.get<Links>()

    val error = kotlin.runCatching { koin.get<FeedSource>().page(1) }.exceptionOrNull()
    assertEquals(ErrorKind.HTTP, (error as AppError).kind)
    assertEquals(503, error.httpCode)
  }
}
