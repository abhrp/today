package com.abhrp.today.main.di

import com.abhrp.today.cache.DatabaseDriverFactory
import com.abhrp.today.remote.config.Identity
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.singleton

actual val platformModule = DI.Module("Shared/Platform") {
  bind<DatabaseDriverFactory>() with singleton { DatabaseDriverFactory() }
  bind<Identity>() with singleton { Identity() }
}
