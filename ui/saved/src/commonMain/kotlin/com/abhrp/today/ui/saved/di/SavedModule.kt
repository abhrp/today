package com.abhrp.today.ui.saved.di

import com.abhrp.today.ui.saved.presentation.SavedViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val savedModule = module {
  viewModelOf(::SavedViewModel)
}
