package com.abhrp.today.main.di

import com.abhrp.today.cache.Database
import com.abhrp.today.cache.DatabaseDriverFactory
import com.abhrp.today.cache.impl.article.ArticleCacheImpl
import com.abhrp.today.cache.impl.feed.NewsCacheImpl
import com.abhrp.today.cache.impl.saved_article.SavedArticleCacheImpl
import com.abhrp.today.cache.impl.search.RecentSearchCacheImpl
import com.abhrp.today.cache.impl.section.SectionCacheImpl
import com.abhrp.today.cache.impl.settings.SettingsCacheImpl
import com.abhrp.today.data.repository.ArticleRepositoryImpl
import com.abhrp.today.data.repository.LocalNewsRepositoryImpl
import com.abhrp.today.data.repository.NewsRepositoryImpl
import com.abhrp.today.data.repository.SavedArticleRepositoryImpl
import com.abhrp.today.data.repository.SearchRepositoryImpl
import com.abhrp.today.data.repository.SectionRepositoryImpl
import com.abhrp.today.data.repository.SettingsRepositoryImpl
import com.abhrp.today.data.repository.TopStoriesRepositoryImpl
import com.abhrp.today.data.store.article.ArticleCache
import com.abhrp.today.data.store.article.ArticleRemote
import com.abhrp.today.data.store.feed.NewsCache
import com.abhrp.today.data.store.feed.NewsRemote
import com.abhrp.today.data.store.local_news.LocalNewsRemote
import com.abhrp.today.data.store.saved_article.SavedArticleCache
import com.abhrp.today.data.store.search.RecentSearchCache
import com.abhrp.today.data.store.search.SearchRemote
import com.abhrp.today.data.store.section.SectionCache
import com.abhrp.today.data.store.section.SectionRemote
import com.abhrp.today.data.store.settings.SettingsCache
import com.abhrp.today.data.store.top_stories.TopStoriesRemote
import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.repository.LocalNewsRepository
import com.abhrp.today.domain.repository.NewsRepository
import com.abhrp.today.domain.repository.SavedArticleRepository
import com.abhrp.today.domain.repository.SearchRepository
import com.abhrp.today.domain.repository.SectionRepository
import com.abhrp.today.domain.repository.SettingsRepository
import com.abhrp.today.domain.repository.TopStoriesRepository
import com.abhrp.today.domain.usecase.AddRecentSearchUseCase
import com.abhrp.today.domain.usecase.ClearRecentSearchesUseCase
import com.abhrp.today.domain.usecase.GetArticleUseCase
import com.abhrp.today.domain.usecase.GetFeedItemUseCase
import com.abhrp.today.domain.usecase.GetLocalNewsUseCase
import com.abhrp.today.domain.usecase.GetNewsUseCase
import com.abhrp.today.domain.usecase.GetRelatedStoriesUseCase
import com.abhrp.today.domain.usecase.GetSectionsUseCase
import com.abhrp.today.domain.usecase.GetTopStoriesUseCase
import com.abhrp.today.domain.usecase.ObserveArticleSavedUseCase
import com.abhrp.today.domain.usecase.ObserveEditionUseCase
import com.abhrp.today.domain.usecase.ObserveLocalNewsChoiceUseCase
import com.abhrp.today.domain.usecase.ObserveRecentSearchesUseCase
import com.abhrp.today.domain.usecase.ObserveSavedArticlesUseCase
import com.abhrp.today.domain.usecase.RemoveSavedArticleUseCase
import com.abhrp.today.domain.usecase.SaveArticleUseCase
import com.abhrp.today.domain.usecase.SearchNewsUseCase
import com.abhrp.today.domain.usecase.SetEditionUseCase
import com.abhrp.today.domain.usecase.SetLocalNewsChoiceUseCase
import com.abhrp.today.remote.config.ApiConfig
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.impl.article.ArticleRemoteImpl
import com.abhrp.today.remote.impl.feed.NewsRemoteImpl
import com.abhrp.today.remote.impl.local_news.LocalNewsRemoteImpl
import com.abhrp.today.remote.impl.search.SearchRemoteImpl
import com.abhrp.today.remote.impl.section.SectionRemoteImpl
import com.abhrp.today.remote.impl.top_stories.TopStoriesRemoteImpl
import org.koin.core.module.Module
import org.koin.dsl.module

/** Facts about the running app that only the platform knows. */
class AppEnvironment(
  /** True for debuggable builds; turns on HTTP logging (secrets redacted). */
  val isDebug: Boolean,
)

/**
 * The single dependency graph for shared code, used by Android (with its feature modules added)
 * and iOS. Every call builds new Module objects: Koin keeps a single's instance in its module, so
 * reusing one Module across Koin apps (as tests do) would share instances between them.
 * [platformModule] supplies the platform-specific pieces: DatabaseDriverFactory, Identity,
 * PlaceFinder and [AppEnvironment].
 */
fun sharedModules(): List<Module> =
  listOf(platformModule(), remoteModule(), cacheModule(), dataModule(), domainModule())

internal expect fun platformModule(): Module

private fun remoteModule() = module {
  single { ApiConfig(identity = get(), isDebug = get<AppEnvironment>().isDebug) }
  single { NetworkInteractor(get<ApiConfig>()) }
  single<NewsRemote> { NewsRemoteImpl(get()) }
  single<ArticleRemote> { ArticleRemoteImpl(get()) }
  single<SearchRemote> { SearchRemoteImpl(get()) }
  single<SectionRemote> { SectionRemoteImpl(get()) }
  single<TopStoriesRemote> { TopStoriesRemoteImpl(get()) }
  single<LocalNewsRemote> { LocalNewsRemoteImpl(get()) }
}

private fun cacheModule() = module {
  // One database (and so one SQLite connection) for the whole process.
  single { Database(get<DatabaseDriverFactory>()) }
  single<NewsCache> { NewsCacheImpl(get()) }
  single<ArticleCache> { ArticleCacheImpl(get()) }
  single<SavedArticleCache> { SavedArticleCacheImpl(get()) }
  single<RecentSearchCache> { RecentSearchCacheImpl(get()) }
  single<SectionCache> { SectionCacheImpl(get()) }
  single<SettingsCache> { SettingsCacheImpl(get()) }
}

private fun dataModule() = module {
  single<NewsRepository> { NewsRepositoryImpl(get(), get()) }
  single<ArticleRepository> { ArticleRepositoryImpl(get(), get()) }
  single<SavedArticleRepository> { SavedArticleRepositoryImpl(get()) }
  single<SearchRepository> { SearchRepositoryImpl(get(), get()) }
  single<SectionRepository> { SectionRepositoryImpl(get(), get()) }
  single<TopStoriesRepository> { TopStoriesRepositoryImpl(get()) }
  single<LocalNewsRepository> { LocalNewsRepositoryImpl(get()) }
  single<SettingsRepository> { SettingsRepositoryImpl(get()) }
}

private fun domainModule() = module {
  factory { GetNewsUseCase(get()) }
  factory { GetArticleUseCase(get()) }
  factory { GetFeedItemUseCase(get()) }
  factory { GetRelatedStoriesUseCase(get()) }
  factory { SaveArticleUseCase(get()) }
  factory { RemoveSavedArticleUseCase(get()) }
  factory { ObserveSavedArticlesUseCase(get()) }
  factory { ObserveArticleSavedUseCase(get()) }
  factory { SearchNewsUseCase(get()) }
  factory { GetSectionsUseCase(get()) }
  factory { GetTopStoriesUseCase(get(), get()) }
  factory { ObserveEditionUseCase(get()) }
  factory { SetEditionUseCase(get()) }
  factory { GetLocalNewsUseCase(get(), get(), get()) }
  factory { ObserveLocalNewsChoiceUseCase(get()) }
  factory { SetLocalNewsChoiceUseCase(get()) }
  factory { ObserveRecentSearchesUseCase(get()) }
  factory { AddRecentSearchUseCase(get()) }
  factory { ClearRecentSearchesUseCase(get()) }
}
