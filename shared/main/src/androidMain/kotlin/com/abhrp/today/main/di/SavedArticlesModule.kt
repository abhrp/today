package com.abhrp.today.main.di

import com.abhrp.today.cache.Database
import com.abhrp.today.cache.impl.saved_article.SavedArticleCacheImpl
import com.abhrp.today.data.repository.SavedArticleRepositoryImpl
import com.abhrp.today.data.store.saved_article.SavedArticleCache
import com.abhrp.today.domain.repository.SavedArticleRepository
import com.abhrp.today.domain.usecase.get_article_saved_status.GetArticleSavedStatusUseCase
import com.abhrp.today.domain.usecase.get_article_saved_status.GetArticleSavedStatusUseCaseImpl
import com.abhrp.today.domain.usecase.get_saved_articles.GetSavedArticlesUseCase
import com.abhrp.today.domain.usecase.get_saved_articles.GetSavedArticlesUseCaseImpl
import com.abhrp.today.domain.usecase.save_article.SaveArticleUseCase
import com.abhrp.today.domain.usecase.save_article.SaveArticleUseCaseImpl
import com.abhrp.today.main.interactors.get_article_saved_status.GetArticleSavedStatusInteractor
import com.abhrp.today.main.interactors.get_article_saved_status.GetArticleSavedStatusInteractorImpl
import com.abhrp.today.main.interactors.get_saved_articles.GetSavedArticlesInteractor
import com.abhrp.today.main.interactors.get_saved_articles.GetSavedArticlesInteractorImpl
import com.abhrp.today.main.interactors.save_article.SaveArticleInteractor
import com.abhrp.today.main.interactors.save_article.SaveArticleInteractorImpl
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
internal object SavedArticlesModule {
  @Provides
  @Reusable
  fun provideSavedArticleCache(database: Database): SavedArticleCache = SavedArticleCacheImpl(database)

  @Provides
  @Reusable
  fun provideSavedArticleRepository(savedArticleCache: SavedArticleCache): SavedArticleRepository = SavedArticleRepositoryImpl(savedArticleCache)

  @Provides
  @Reusable
  fun provideSaveArticleUseCase(savedArticleRepository: SavedArticleRepository): SaveArticleUseCase = SaveArticleUseCaseImpl(savedArticleRepository)

  @Provides
  @Reusable
  fun provideGetSavedArticlesUseCase(savedArticleRepository: SavedArticleRepository): GetSavedArticlesUseCase = GetSavedArticlesUseCaseImpl(savedArticleRepository)

  @Provides
  @Reusable
  fun provideGetArticleSavedStatusUseCase(savedArticleRepository: SavedArticleRepository): GetArticleSavedStatusUseCase = GetArticleSavedStatusUseCaseImpl(savedArticleRepository)

  @Provides
  @Reusable
  fun provideSaveArticleInteractor(saveArticleUseCase: SaveArticleUseCase): SaveArticleInteractor = SaveArticleInteractorImpl(saveArticleUseCase)

  @Provides
  @Reusable
  fun provideGetSavedArticlesInteractor(getSavedArticlesUseCase: GetSavedArticlesUseCase): GetSavedArticlesInteractor = GetSavedArticlesInteractorImpl(getSavedArticlesUseCase)

  @Provides
  @Reusable
  fun provideGetArticleSavedStatusInteractor(getArticleSavedStatusUseCase: GetArticleSavedStatusUseCase): GetArticleSavedStatusInteractor = GetArticleSavedStatusInteractorImpl(getArticleSavedStatusUseCase)
}