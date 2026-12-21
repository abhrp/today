package com.abhrp.today.main.di

import com.abhrp.today.cache.Database
import com.abhrp.today.cache.DatabaseDriverFactory
import com.abhrp.today.cache.impl.article.ArticleCacheImpl
import com.abhrp.today.cache.impl.feed.NewsCacheImpl
import com.abhrp.today.cache.impl.saved_article.SavedArticleCacheImpl
import com.abhrp.today.data.store.article.ArticleCache
import com.abhrp.today.data.store.feed.NewsCache
import com.abhrp.today.data.store.saved_article.SavedArticleCache
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
internal val cacheModule = DI.Module("Shared/Cache") {
  bind<Database>() with singleton { Database(instance<DatabaseDriverFactory>()) }
  bind<NewsCache>() with singleton { NewsCacheImpl(instance()) }
  bind<ArticleCache>() with singleton { ArticleCacheImpl(instance()) }
  bind<SavedArticleCache>() with singleton { SavedArticleCacheImpl(instance()) }
}