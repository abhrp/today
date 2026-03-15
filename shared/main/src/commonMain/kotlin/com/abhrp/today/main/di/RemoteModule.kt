package com.abhrp.today.main.di

import com.abhrp.today.data.store.article.ArticleRemote
import com.abhrp.today.data.store.feed.NewsRemote
import com.abhrp.today.remote.BuildKonfig
import com.abhrp.today.remote.config.ApiConfig
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.config.ResponseProcessor
import com.abhrp.today.remote.impl.article.ArticleRemoteImpl
import com.abhrp.today.remote.impl.feed.NewsRemoteImpl
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import kotlin.native.concurrent.SharedImmutable

@SharedImmutable
val remoteModule = DI.Module("Shared/Remote") {
  bind<ApiConfig>() with singleton { ApiConfig(instance(), isDebug = BuildKonfig.DEBUG) }
  bind<ResponseProcessor>() with singleton { ResponseProcessor() }
  bind<NetworkInteractor>() with singleton { NetworkInteractor(instance(), instance()) }
  bind<NewsRemote>() with singleton { NewsRemoteImpl(instance()) }
  bind<ArticleRemote>() with singleton { ArticleRemoteImpl(instance()) }
}