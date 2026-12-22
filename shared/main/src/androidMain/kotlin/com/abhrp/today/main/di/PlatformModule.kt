package com.abhrp.today.main.di

import android.content.pm.ApplicationInfo
import com.abhrp.today.cache.DatabaseDriverFactory
import com.abhrp.today.domain.location.PlaceFinder
import com.abhrp.today.location.AndroidPlaceFinder
import com.abhrp.today.remote.config.Identity
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual fun platformModule(): Module = module {
  single { DatabaseDriverFactory(androidContext()) }
  single { Identity(androidContext()) }
  single<PlaceFinder> { AndroidPlaceFinder(androidContext()) }
  single {
    // Debuggable comes from the app's build type, so release builds never log HTTP traffic.
    val flags = androidContext().applicationInfo.flags
    AppEnvironment(isDebug = flags and ApplicationInfo.FLAG_DEBUGGABLE != 0)
  }
}
