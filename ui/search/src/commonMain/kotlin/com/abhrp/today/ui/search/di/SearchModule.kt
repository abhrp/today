package com.abhrp.today.ui.search.di

import com.abhrp.today.ui.search.presentation.SearchViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val searchModule = module {
  viewModelOf(::SearchViewModel)
}
