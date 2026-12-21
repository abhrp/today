package com.abhrp.today.main.di

import android.content.Context
import com.abhrp.today.cache.Database
import com.abhrp.today.cache.DatabaseDriverFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
  @Singleton
  @Provides
  fun provideDatabaseFactory(@ApplicationContext context: Context): DatabaseDriverFactory =
    DatabaseDriverFactory(context)

  @Singleton
  @Provides
  fun provideDatabase(databaseDriverFactory: DatabaseDriverFactory) =
    Database(databaseDriverFactory)
}