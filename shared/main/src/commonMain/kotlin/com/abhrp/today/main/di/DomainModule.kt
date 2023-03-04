package com.abhrp.today.main.di

import com.abhrp.today.domain.usecase.get_article.GetArticleUseCase
import com.abhrp.today.domain.usecase.get_article.GetArticleUseCaseImpl
import com.abhrp.today.domain.usecase.get_article.GetNewsItemFromCacheUseCase
import com.abhrp.today.domain.usecase.get_article.GetNewsItemFromCacheUseCaseImpl
import com.abhrp.today.domain.usecase.get_article_saved_status.GetArticleSavedStatusUseCase
import com.abhrp.today.domain.usecase.get_article_saved_status.GetArticleSavedStatusUseCaseImpl
import com.abhrp.today.domain.usecase.get_news.GetNewsUseCase
import com.abhrp.today.domain.usecase.get_news.GetNewsUseCaseImpl
import com.abhrp.today.domain.usecase.get_saved_articles.GetSavedArticlesUseCase
import com.abhrp.today.domain.usecase.get_saved_articles.GetSavedArticlesUseCaseImpl
import com.abhrp.today.domain.usecase.save_article.SaveArticleUseCase
import com.abhrp.today.domain.usecase.save_article.SaveArticleUseCaseImpl
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import kotlin.native.concurrent.SharedImmutable

@SharedImmutable
internal val domainModule = DI.Module("Shared/Main") {
  bind<GetNewsUseCase>() with singleton { GetNewsUseCaseImpl(instance()) }
  bind<GetArticleUseCase>() with singleton { GetArticleUseCaseImpl(instance()) }
  bind<GetNewsItemFromCacheUseCase>() with singleton { GetNewsItemFromCacheUseCaseImpl(instance()) }
  bind<SaveArticleUseCase>() with singleton { SaveArticleUseCaseImpl(instance()) }
  bind<GetSavedArticlesUseCase>() with singleton { GetSavedArticlesUseCaseImpl(instance()) }
  bind<GetArticleSavedStatusUseCase>() with singleton { GetArticleSavedStatusUseCaseImpl(instance()) }
}