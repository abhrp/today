package com.abhrp.today.main.di

import com.abhrp.today.cache.Database
import com.abhrp.today.cache.impl.NewsCacheImpl
import com.abhrp.today.data.repository.NewsRepositoryImpl
import com.abhrp.today.data.store.NewsCache
import com.abhrp.today.data.store.NewsRemote
import com.abhrp.today.domain.repository.NewsRepository
import com.abhrp.today.domain.usecase.get_news.GetNewsUseCase
import com.abhrp.today.domain.usecase.get_news.GetNewsUseCaseImpl
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import com.abhrp.today.main.interactors.get_news.GetNewsInteractorImpl
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.impl.NewsRemoteImpl
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object FeedModule {

  @Provides
  @Reusable
  fun provideNewsRemote(networkInteractor: NetworkInteractor): NewsRemote = NewsRemoteImpl(networkInteractor)

  @Provides
  @Reusable
  fun provideNewsCache(database: Database): NewsCache = NewsCacheImpl(database)

  @Provides
  @Reusable
  fun provideNewsRepository(newsRemote: NewsRemote, newsCache: NewsCache): NewsRepository = NewsRepositoryImpl(newsRemote, newsCache)

  @Provides
  @Reusable
  fun provideGetNewsUseCase(repository: NewsRepository): GetNewsUseCase = GetNewsUseCaseImpl(repository)

  @Provides
  @Reusable
  fun provideGetNewsInteractor(getNewsUseCase: GetNewsUseCase): GetNewsInteractor = GetNewsInteractorImpl(getNewsUseCase = getNewsUseCase)
}