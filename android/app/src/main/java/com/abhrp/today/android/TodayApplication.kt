package com.abhrp.today.android

import android.app.Application
import com.abhrp.today.android.article.di.articleModule
import com.abhrp.today.android.feed.di.feedModule
import com.abhrp.today.android.saved.di.savedModule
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

/** The whole graph: shared code (also used by iOS) plus the Android feature screens. */
internal fun appModules(): List<Module> = sharedModules() + listOf(feedModule, articleModule, savedModule)
