package com.abhrp.today.android

import android.app.Application
import com.abhrp.today.ui.app.uiModules
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.main.di.sharedModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.Module

class TodayApplication : Application() {
  override fun onCreate() {
    super.onCreate()
    // Release builds keep AppLogger's default: warnings and errors only, no exception details.
    AppLogger.configure(verbose = BuildConfig.DEBUG)
    startKoin {
      androidContext(this@TodayApplication)
      modules(appModules())
    }
  }
}

/** The whole graph: data and domain, plus the screens. iOS uses the same modules. */
internal fun appModules(): List<Module> = sharedModules() + uiModules()
