package com.abhrp.today.android.core.navigation

import android.net.Uri
import androidx.navigation.NavHostController
import com.abhrp.today.android.core.navigation.AppRoutes.BROWSER

sealed interface NavigationHandler {
  fun navigate(navHostController: NavHostController)
}

object AppRoutes: NavigationHandler {
  const val HOME = "Home"
  const val SEARCH = "Search"
  const val SAVED = "Saved"
  const val ACCOUNT = "Account"
  const val ARTICLE = "Article?itemId={itemId}&articleId={articleId}"
  const val BROWSER = "Browser?url={url}"

  override fun navigate(navHostController: NavHostController) = Unit
}

object NavParams: NavigationHandler {
  const val ITEM_ID = "itemId"
  const val ARTICLE_ID = "articleId"
  const val URL = "url"

  override fun navigate(navHostController: NavHostController) = Unit
}

object ArticleNav: NavigationHandler {
  private var itemId: String? = null
  private var articleId: String? = null

  fun itemId(id: String): ArticleNav {
    itemId = id
    return this
  }

  fun articleId(id: String): ArticleNav {
    articleId = id
    return this
  }

  override fun navigate(navHostController: NavHostController) {
    val path = when {
      !articleId.isNullOrBlank() -> "Article?articleId=${Uri.encode(articleId)}"
      !itemId.isNullOrBlank() -> "Article?itemId=${Uri.encode(itemId)}"
      else -> null
    }
    itemId = null
    articleId = null
    if (path != null) {
      navHostController.navigate(path)
    }
  }
}

object BrowserNav: NavigationHandler {
  private var url: String? = null

  fun url(url: String): BrowserNav {
    this.url = url
    return this
  }

  override fun navigate(navHostController: NavHostController) {
    url?.let {
      // Encode so "?", "&", "#" in the target URL are not parsed as part of the route.
      val path = BROWSER.replace("{url}", Uri.encode(it))
      navHostController.navigate(path)
    }
    url = null
  }
}