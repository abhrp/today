package com.abhrp.today.main.di

import android.app.Application
import com.abhrp.today.cache.DatabaseDriverFactory
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.multiton

actual val platformCacheModule = DI.Module("Shared/PlatformCache") {
  bind<DatabaseDriverFactory>() with multiton { app: Application -> DatabaseDriverFactory(app.applicationContext) }
}