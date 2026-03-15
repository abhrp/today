package com.abhrp.today.main.di

import android.content.Context
import com.abhrp.today.remote.config.ApiConfig
import com.abhrp.today.remote.config.NetworkConstants
import com.abhrp.today.remote.config.Identity
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.config.ResponseProcessor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

  @Singleton
  @Provides
  fun provideIdentity(@ApplicationContext context: Context) = Identity(context)

  @Singleton
  @Provides
  fun provideApiConfig(identity: Identity): ApiConfig = ApiConfig(identity, isDebug = NetworkConstants.IS_DEBUG)

  @Singleton
  @Provides
  fun provideResponseProcessor(): ResponseProcessor = ResponseProcessor()

  @Singleton
  @Provides
  fun provideNetworkInteractor(
    apiConfig: ApiConfig,
    responseProcessor: ResponseProcessor
  ): NetworkInteractor = NetworkInteractor(apiConfig, responseProcessor)
}