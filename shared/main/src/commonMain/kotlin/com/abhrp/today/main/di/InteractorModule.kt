package com.abhrp.today.main.di

import com.abhrp.today.main.interactors.get_article.GetArticleInteractor
import com.abhrp.today.main.interactors.get_article.GetArticleInteractorImpl
import com.abhrp.today.main.interactors.get_article.GetNewsItemFromCacheInteractor
import com.abhrp.today.main.interactors.get_article.GetNewsItemFromCacheInteractorImpl
import com.abhrp.today.main.interactors.get_article_saved_status.GetArticleSavedStatusInteractor
import com.abhrp.today.main.interactors.get_article_saved_status.GetArticleSavedStatusInteractorImpl
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import com.abhrp.today.main.interactors.get_news.GetNewsInteractorImpl
import com.abhrp.today.main.interactors.get_saved_articles.GetSavedArticlesInteractor
import com.abhrp.today.main.interactors.get_saved_articles.GetSavedArticlesInteractorImpl
import com.abhrp.today.main.interactors.save_article.SaveArticleInteractor
import com.abhrp.today.main.interactors.save_article.SaveArticleInteractorImpl
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import kotlin.native.concurrent.SharedImmutable

@SharedImmutable
internal val interactorModule = DI.Module("Shared/Interactor") {
  bind<GetNewsInteractor>() with singleton { GetNewsInteractorImpl(instance()) }
  bind<GetArticleInteractor>() with singleton { GetArticleInteractorImpl(instance()) }
  bind<GetNewsItemFromCacheInteractor>() with singleton { GetNewsItemFromCacheInteractorImpl(instance()) }
  bind<SaveArticleInteractor>() with singleton { SaveArticleInteractorImpl(instance()) }
  bind<GetArticleSavedStatusInteractor>() with singleton { GetArticleSavedStatusInteractorImpl(instance()) }
  bind<GetSavedArticlesInteractor>() with singleton { GetSavedArticlesInteractorImpl(instance()) }
}