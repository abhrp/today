package com.abhrp.today.main.di

import com.abhrp.today.cache.DatabaseDriverFactory
import com.abhrp.today.remote.config.Identity
import com.abhrp.today.remote.config.NetworkConstants
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual fun platformModule(): Module = module {
  single { DatabaseDriverFactory() }
  single { Identity() }
  single { AppEnvironment(isDebug = NetworkConstants.IS_DEBUG) }
}
