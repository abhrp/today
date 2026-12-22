package com.abhrp.today.main.ios

import com.abhrp.today.domain.usecase.GetArticleUseCase
import com.abhrp.today.domain.usecase.GetNewsUseCase
import com.abhrp.today.domain.usecase.ObserveSavedArticlesUseCase
import com.abhrp.today.main.di.sharedModules
import com.abhrp.today.ui.app.uiModules
import kotlin.test.Test
import org.koin.dsl.koinApplication

/** Builds the real iOS graph, with its SQLite file and Darwin HTTP engine. */
class IosGraphTest {
  @Test
  fun iosBindingsResolve() {
    val koin = koinApplication { modules(sharedModules() + uiModules()) }.koin
    koin.get<GetNewsUseCase>()
    koin.get<GetArticleUseCase>()
    koin.get<ObserveSavedArticlesUseCase>()
  }
}
