package com.abhrp.today.ui.feed.di

import com.abhrp.today.ui.feed.presentation.FeedViewModel
import com.abhrp.today.ui.feed.presentation.LocalNewsViewModel
import com.abhrp.today.ui.feed.presentation.MostViewedViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val feedModule = module {
  viewModelOf(::FeedViewModel)
  viewModelOf(::MostViewedViewModel)
  viewModelOf(::LocalNewsViewModel)
}
