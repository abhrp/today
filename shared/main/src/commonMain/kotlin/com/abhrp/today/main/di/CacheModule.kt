package com.abhrp.today.main.di

import com.abhrp.today.cache.Database
import com.abhrp.today.cache.impl.NewsCacheImpl
import com.abhrp.today.data.store.NewsCache
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import kotlin.native.concurrent.SharedImmutable

@SharedImmutable
internal val cacheModule = DI.Module("Shared/Cache") {
  bind<Database>() with singleton { Database(instance()) }
  bind<NewsCache>() with singleton { NewsCacheImpl(instance()) }
}