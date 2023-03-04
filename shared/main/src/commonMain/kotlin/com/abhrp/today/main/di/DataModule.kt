package com.abhrp.today.main.di

import com.abhrp.today.data.repository.ArticleRepositoryImpl
import com.abhrp.today.data.repository.NewsRepositoryImpl
import com.abhrp.today.data.repository.SavedArticleRepositoryImpl
import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.repository.NewsRepository
import com.abhrp.today.domain.repository.SavedArticleRepository
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import kotlin.native.concurrent.SharedImmutable

@SharedImmutable
internal val dataModule = DI.Module("Shared/Data") {
  bind<NewsRepository>() with singleton { NewsRepositoryImpl(instance(), instance()) }
  bind<ArticleRepository>() with singleton { ArticleRepositoryImpl(instance(), instance()) }
  bind<SavedArticleRepository>() with singleton { SavedArticleRepositoryImpl(instance()) }
}