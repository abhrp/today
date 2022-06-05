package com.abhrp.today.android.feed.di

import com.abhrp.today.main.SharedProvider
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@InstallIn(ViewModelComponent::class)
@Module
internal class FeedModule {
  @Provides
  fun getNewsInteractor(): GetNewsInteractor = SharedProvider.getNewsInteractor
}