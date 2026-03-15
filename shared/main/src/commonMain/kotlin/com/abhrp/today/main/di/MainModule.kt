package com.abhrp.today.main.di

import org.kodein.di.DI
internal val mainDI = DI {
  importAll(
    remoteModule,
    dataModule,
    domainModule,
    interactorModule,
    platformModule,
    cacheModule,
  )
}