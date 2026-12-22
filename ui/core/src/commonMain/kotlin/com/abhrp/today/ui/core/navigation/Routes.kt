package com.abhrp.today.ui.core.navigation

import androidx.navigation.NavController
import kotlinx.serialization.Serializable

// Type-safe Navigation routes: arguments are typed properties that Navigation encodes itself,
// so ids and URLs containing "?", "&", "#" or "/" cannot break or inject into a route.

@Serializable
data object HomeRoute

@Serializable
data object SearchRoute

@Serializable
data object SavedRoute

@Serializable
data object SettingsRoute

@Serializable
data object MostViewedRoute

@Serializable
data object LocalNewsRoute

/** Opens an article by [articleId], or by feed [itemId] when the article id is not known yet. */
@Serializable
data class ArticleRoute(val itemId: String? = null, val articleId: String? = null) {
  companion object {
    /** Prefers the article id; null when neither id is usable. */
    fun of(itemId: String? = null, articleId: String? = null): ArticleRoute? = when {
      !articleId.isNullOrBlank() -> ArticleRoute(articleId = articleId)
      !itemId.isNullOrBlank() -> ArticleRoute(itemId = itemId)
      else -> null
    }
  }
}

@Serializable
data class BrowserRoute(val url: String)

fun NavController.navigateToArticle(itemId: String? = null, articleId: String? = null) {
  ArticleRoute.of(itemId = itemId, articleId = articleId)?.let { navigate(it) }
}

fun NavController.navigateToBrowser(url: String) {
  navigate(BrowserRoute(url))
}
