package com.abhrp.today.main.api

import org.koin.dsl.module

/** Bindings for the iOS facades; added to the iOS graph on top of sharedModules(). */
fun apiModule() = module {
  factory { FeedSource(get()) }
  factory { ArticleReader(get(), get()) }
  factory { SavedArticles(get(), get(), get(), get()) }
  factory { Links() }
}
