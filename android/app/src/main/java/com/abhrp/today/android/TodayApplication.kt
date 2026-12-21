package com.abhrp.today.android

import android.app.Application
import com.abhrp.today.common.logging.AppLogger
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TodayApplication : Application() {
  override fun onCreate() {
    super.onCreate()
    // Release builds keep AppLogger's default: warnings and errors only, no exception details.
    AppLogger.configure(verbose = BuildConfig.DEBUG)
  }
}
