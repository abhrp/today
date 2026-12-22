package com.abhrp.today.ui.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.ui.core.navigation.ArticleRoute
import com.abhrp.today.ui.core.navigation.BrowserRoute
import com.abhrp.today.ui.core.navigation.LocalNewsRoute
import com.abhrp.today.ui.core.navigation.MostViewedRoute
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Where the open screens are written down between launches. */
interface ScreenStore {
  fun load(): String?
  fun save(screens: String)
}

/** The selected tab and the screens opened on top of it, bottom first. */
@Serializable
internal data class OpenScreens(val tab: TopLevelTab, val opened: List<Opened>) {
  @Serializable
  data class Opened(
    val article: ArticleRoute? = null,
    val browser: BrowserRoute? = null,
    val mostViewed: MostViewedRoute? = null,
    val localNews: LocalNewsRoute? = null,
  ) {
    val route: Any? get() = article ?: browser ?: mostViewed ?: localNews
  }
}

/** Reopens the screens from the last launch, then records every change. */
@Composable
internal fun KeepOpenScreens(navController: NavHostController, store: ScreenStore) {
  LaunchedEffect(navController, store) {
    // The first entry arrives once NavHost has set the graph; navigating before that throws.
    navController.currentBackStackEntryFlow.first()
    store.load()?.let { saved ->
      try {
        navController.open(Json.decodeFromString<OpenScreens>(saved))
      } catch (e: SerializationException) {
        // Written by another version of the app; start on the first tab.
        AppLogger.e("Cannot restore open screens", e)
      }
    }
    navController.currentBackStack.collect { stack ->
      openScreens(stack)?.let { store.save(Json.encodeToString(it)) }
    }
  }
}

private fun NavHostController.open(screens: OpenScreens) {
  if (screens.tab != TopLevelTab.HOME) navigateToTab(screens.tab.route)
  screens.opened.forEach { screen -> screen.route?.let { navigate(it) } }
}

private fun openScreens(stack: List<NavBackStackEntry>): OpenScreens? {
  fun tabOf(entry: NavBackStackEntry) = TopLevelTab.entries.firstOrNull { entry.destination.hasRoute(it.route::class) }
  val tabIndex = stack.indexOfLast { tabOf(it) != null }
  val tab = stack.getOrNull(tabIndex)?.let(::tabOf) ?: return null
  return OpenScreens(
    tab = tab,
    opened = stack.drop(tabIndex + 1).mapNotNull { entry ->
      when {
        entry.destination.hasRoute<ArticleRoute>() -> OpenScreens.Opened(article = entry.toRoute<ArticleRoute>())
        entry.destination.hasRoute<BrowserRoute>() -> OpenScreens.Opened(browser = entry.toRoute<BrowserRoute>())
        entry.destination.hasRoute<MostViewedRoute>() -> OpenScreens.Opened(mostViewed = MostViewedRoute)
        entry.destination.hasRoute<LocalNewsRoute>() -> OpenScreens.Opened(localNews = LocalNewsRoute)
        else -> null
      }
    },
  )
}
