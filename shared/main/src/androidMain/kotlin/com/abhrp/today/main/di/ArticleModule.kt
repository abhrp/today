package com.abhrp.today.main.di

import com.abhrp.today.data.repository.ArticleRepositoryImpl
import com.abhrp.today.data.store.article.ArticleRemote
import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.usecase.get_article.GetArticleUseCase
import com.abhrp.today.domain.usecase.get_article.GetArticleUseCaseImpl
import com.abhrp.today.main.interactors.get_article.GetArticleInteractor
import com.abhrp.today.main.interactors.get_article.GetArticleInteractorImpl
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
  fun providesArticleRepository(articleRemote: ArticleRemote): ArticleRepository =
    ArticleRepositoryImpl(articleRemote)

  @Provides
  @Reusable
  fun provideGetArticleUseCase(articleRepository: ArticleRepository): GetArticleUseCase =
    GetArticleUseCaseImpl(articleRepository)

  @Provides
  @Reusable
  fun provideGetArticleInteractor(getArticleUseCase: GetArticleUseCase): GetArticleInteractor =
    GetArticleInteractorImpl(getArticleUseCase = getArticleUseCase)
}