package com.abhrp.today.remote.di

import com.abhrp.today.remote.NewsRepository
import com.abhrp.today.remote.NewsRepositoryImpl
import com.abhrp.today.remote.config.ApiConfig
import com.abhrp.today.remote.config.NewsApi
import com.abhrp.today.remote.config.NewsApiImpl
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import kotlin.native.concurrent.SharedImmutable

@SharedImmutable
private val container = DI {
  bind<ApiConfig>() with instance(ApiConfig())
  bind<NewsApi>() with singleton { NewsApiImpl(instance()) }
  bind<NewsRepository>() with singleton { NewsRepositoryImpl(instance()) }
}

class Injector {
  val newsRepository: NewsRepository by container.instance()
}