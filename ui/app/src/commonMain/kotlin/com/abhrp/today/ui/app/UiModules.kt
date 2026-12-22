package com.abhrp.today.ui.app

import com.abhrp.today.ui.article.di.articleModule
import com.abhrp.today.ui.feed.di.feedModule
import com.abhrp.today.ui.saved.di.savedModule
import com.abhrp.today.ui.search.di.searchModule
import com.abhrp.today.ui.settings.di.settingsModule
import org.koin.core.module.Module

/** ViewModels of every screen; they need the shared modules in the same Koin application. */
fun uiModules(): List<Module> = listOf(feedModule, articleModule, savedModule, searchModule, settingsModule)
