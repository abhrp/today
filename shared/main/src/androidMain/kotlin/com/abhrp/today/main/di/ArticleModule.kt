package com.abhrp.today.main.di

import com.abhrp.today.cache.Database
import com.abhrp.today.cache.impl.article.ArticleCacheImpl
import com.abhrp.today.data.repository.ArticleRepositoryImpl
import com.abhrp.today.data.store.article.ArticleCache
import com.abhrp.today.data.store.article.ArticleRemote
import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.usecase.get_article.GetArticleUseCase
import com.abhrp.today.domain.usecase.get_article.GetArticleUseCaseImpl
import com.abhrp.today.domain.usecase.get_article.GetNewsItemFromCacheUseCase
import com.abhrp.today.domain.usecase.get_article.GetNewsItemFromCacheUseCaseImpl
import com.abhrp.today.main.interactors.get_article.GetArticleInteractor
import com.abhrp.today.main.interactors.get_article.GetArticleInteractorImpl
import com.abhrp.today.main.interactors.get_article.GetNewsItemFromCacheInteractor
import com.abhrp.today.main.interactors.get_article.GetNewsItemFromCacheInteractorImpl
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.impl.article.ArticleRemoteImpl
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
internal object ArticleModule {

  @Provides
  @Reusable
  fun provideArticleRemote(networkInteractor: NetworkInteractor): ArticleRemote =
    ArticleRemoteImpl(networkInteractor)

  @Provides
  @Reusable
  fun provideArticleCache(database: Database): ArticleCache =
    ArticleCacheImpl(database)

  @Provides
  @Reusable
  fun providesArticleRepository(articleRemote: ArticleRemote, articleCache: ArticleCache): ArticleRepository =
    ArticleRepositoryImpl(articleRemote, articleCache)

  @Provides
  @Reusable
  fun provideGetArticleUseCase(articleRepository: ArticleRepository): GetArticleUseCase =
    GetArticleUseCaseImpl(articleRepository)

  @Provides
  @Reusable
  fun provideGetArticleInteractor(getArticleUseCase: GetArticleUseCase): GetArticleInteractor =
    GetArticleInteractorImpl(getArticleUseCase = getArticleUseCase)

  @Provides
  @Reusable
  fun providesGetNewsItemFromCacheUseCase(articleRepository: ArticleRepository): GetNewsItemFromCacheUseCase =
    GetNewsItemFromCacheUseCaseImpl(articleRepository)

  @Provides
  @Reusable
  fun providesGetNewsItemFromCacheInteractor(getNewsItemFromCacheUseCase: GetNewsItemFromCacheUseCase): GetNewsItemFromCacheInteractor =
    GetNewsItemFromCacheInteractorImpl(getNewsItemFromCacheUseCase)
}