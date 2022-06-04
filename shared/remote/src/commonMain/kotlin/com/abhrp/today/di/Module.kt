package com.abhrp.today.di

import com.abhrp.today.NewsRepository
import com.abhrp.today.NewsRepositoryImpl
import com.abhrp.today.config.ApiConfig
import com.abhrp.today.config.NewsApi
import com.abhrp.today.config.NewsApiImpl
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import kotlin.native.concurrent.ThreadLocal

@ThreadLocal
val container = DI {
  bind<ApiConfig>() with instance(ApiConfig())
  bind<NewsApi>() with singleton { NewsApiImpl(instance()) }
  bind<NewsRepository>() with singleton { NewsRepositoryImpl(instance()) }
}

class Injector {
  val newsRepository: NewsRepository by container.instance()
}