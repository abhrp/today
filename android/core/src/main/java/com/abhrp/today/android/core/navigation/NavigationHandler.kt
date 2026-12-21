package com.abhrp.today.android.core.navigation

import android.net.Uri
import androidx.navigation.NavHostController

object AppRoutes {
  const val HOME = "Home"
  const val SEARCH = "Search"
  const val SAVED = "Saved"
  const val ACCOUNT = "Account"
  const val ARTICLE = "Article?itemId={itemId}&articleId={articleId}"
  const val BROWSER = "Browser?url={url}"
}

object NavParams {
  const val ITEM_ID = "itemId"
  const val ARTICLE_ID = "articleId"
  const val URL = "url"
}

/**
 * Route builders are pure functions: no state is kept between calls, so concurrent or
 * abandoned navigations cannot leak arguments into each other.
 * Arguments are encoded so "?", "&", "#" and "/" are not parsed as part of the route.
 */
object ArticleNav {
  fun route(itemId: String? = null, articleId: String? = null): String? = when {
    !articleId.isNullOrBlank() -> "Article?${NavParams.ARTICLE_ID}=${Uri.encode(articleId)}"
    !itemId.isNullOrBlank() -> "Article?${NavParams.ITEM_ID}=${Uri.encode(itemId)}"
    else -> null
  }
}

object BrowserNav {
  fun route(url: String): String = AppRoutes.BROWSER.replace("{url}", Uri.encode(url))
}

fun NavHostController.navigateToArticle(itemId: String? = null, articleId: String? = null) {
  ArticleNav.route(itemId = itemId, articleId = articleId)?.let { navigate(it) }
}

fun NavHostController.navigateToBrowser(url: String) {
  navigate(BrowserNav.route(url))
}
