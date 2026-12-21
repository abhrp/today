package com.abhrp.today.android.saved.di

import com.abhrp.today.android.saved.presentation.SavedViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val savedModule = module {
  viewModelOf(::SavedViewModel)
}
