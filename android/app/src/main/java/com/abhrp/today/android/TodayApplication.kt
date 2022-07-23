package com.abhrp.today.android

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TodayApplication : Application() {
  override fun onCreate() {
    super.onCreate()
    installDebugTools()
  }
}