package com.abhrp.today.main.di

import android.content.Context
import android.content.pm.ApplicationInfo
import com.abhrp.today.remote.config.ApiConfig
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
  fun provideApiConfig(@ApplicationContext context: Context, identity: Identity): ApiConfig {
    // Debuggable comes from the app's build type, so release builds never log HTTP traffic.
    val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    return ApiConfig(identity, isDebug = isDebuggable)
  }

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