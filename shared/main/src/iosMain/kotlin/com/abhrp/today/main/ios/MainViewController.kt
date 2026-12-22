package com.abhrp.today.main.ios

import androidx.compose.ui.window.ComposeUIViewController
import com.abhrp.today.main.di.sharedModules
import com.abhrp.today.ui.app.ScreenStore
import com.abhrp.today.ui.app.TodayApp
import com.abhrp.today.ui.app.uiModules
import org.koin.core.context.startKoin
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIViewController

/** Starts the Koin graph, the same modules as Android's. Call once, when the app starts. */
fun startToday() {
  startKoin { modules(sharedModules() + uiModules()) }
}

/** The app's UI. Swift only hosts it. */
fun MainViewController(): UIViewController = ComposeUIViewController { TodayApp(screenStore = DefaultsScreenStore) }

private object DefaultsScreenStore : ScreenStore {
  private const val KEY = "openScreens"

  override fun load(): String? = NSUserDefaults.standardUserDefaults.stringForKey(KEY)

  override fun save(screens: String) = NSUserDefaults.standardUserDefaults.setObject(screens, forKey = KEY)
}
