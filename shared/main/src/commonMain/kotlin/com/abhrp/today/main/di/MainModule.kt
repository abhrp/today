package com.abhrp.today.main.di

import org.kodein.di.DI
import kotlin.native.concurrent.SharedImmutable

@SharedImmutable
internal val mainDI = DI {
  importAll(
    remoteModule,
    dataModule,
    domainModule,
    interactorModule,
    platformCacheModule,
    cacheModule,
  )
}