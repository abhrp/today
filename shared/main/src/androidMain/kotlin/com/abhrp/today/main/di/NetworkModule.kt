package com.abhrp.today.main.di

import com.abhrp.today.remote.config.ApiConfig
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.config.ResponseProcessor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

  @Singleton
  @Provides
  fun provideApiConfig(): ApiConfig = ApiConfig()

  @Singleton
  @Provides
  fun provideResponseProcessor(): ResponseProcessor = ResponseProcessor()

  @Singleton
  @Provides
  fun provideNetworkInteractor(apiConfig: ApiConfig, responseProcessor: ResponseProcessor): NetworkInteractor = NetworkInteractor(apiConfig, responseProcessor)
}