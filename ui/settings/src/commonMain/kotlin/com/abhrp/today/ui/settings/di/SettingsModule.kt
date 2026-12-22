package com.abhrp.today.ui.settings.di

import com.abhrp.today.ui.settings.presentation.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsModule = module {
  viewModelOf(::SettingsViewModel)
}
