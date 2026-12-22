package com.abhrp.today.main.di

import com.abhrp.today.cache.DatabaseDriverFactory
import com.abhrp.today.domain.location.PlaceFinder
import com.abhrp.today.location.IosPlaceFinder
import com.abhrp.today.remote.config.Identity
import com.abhrp.today.remote.config.NetworkConstants
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual fun platformModule(): Module = module {
  single { DatabaseDriverFactory() }
  single { Identity() }
  single<PlaceFinder> { IosPlaceFinder() }
  single { AppEnvironment(isDebug = NetworkConstants.IS_DEBUG) }
}
