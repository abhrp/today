package com.abhrp.today.android.feed.di

import com.abhrp.today.android.feed.presentation.FeedViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val feedModule = module {
  viewModelOf(::FeedViewModel)
}
