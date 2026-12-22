package com.abhrp.today.ui.feed.di

import com.abhrp.today.ui.feed.presentation.FeedViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val feedModule = module {
  viewModelOf(::FeedViewModel)
}
