package com.abhrp.today.main.di

import com.abhrp.today.remote.di.remoteModule
import org.kodein.di.DI
import kotlin.native.concurrent.SharedImmutable

@SharedImmutable
internal val mainDI = DI {
  importAll(
    remoteModule,
    dataModule,
    domainModule
  )
}