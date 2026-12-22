package com.abhrp.today.ui.app

import androidx.compose.material.Scaffold
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.abhrp.today.ui.core.navigation.SettingsRoute
import com.abhrp.today.ui.core.navigation.ArticleRoute
import com.abhrp.today.ui.core.navigation.BrowserRoute
import com.abhrp.today.ui.core.navigation.HomeRoute
import com.abhrp.today.ui.core.navigation.LocalNewsRoute
import com.abhrp.today.ui.core.navigation.MostViewedRoute
import com.abhrp.today.ui.core.navigation.SavedRoute
import com.abhrp.today.ui.core.navigation.SearchRoute
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ScreenStoreTest {
  private class MemoryStore(var saved: String? = null) : ScreenStore {
    override fun load() = saved
    override fun save(screens: String) { saved = screens }
  }

  private lateinit var navController: NavHostController

  private fun ComposeUiTest.launchApp(store: ScreenStore) {
    setContent {
      navController = rememberNavController()
      KeepOpenScreens(navController, store)
      // As in TodayApp: Scaffold composes its content, and so sets the graph, only during layout.
      Scaffold {
        NavHost(navController, startDestination = HomeRoute) {
          composable<HomeRoute> {}
          composable<SearchRoute> {}
          composable<SavedRoute> {}
          composable<SettingsRoute> {}
          composable<ArticleRoute> {}
          composable<MostViewedRoute> {}
          composable<LocalNewsRoute> {}
          composable<BrowserRoute> {}
        }
      }
    }
    waitForIdle()
  }

  private val store = MemoryStore()
  private val article = ArticleRoute(articleId = "world/2026/dec/21/story")
  private val browser = BrowserRoute("https://www.theguardian.com/uk?a=1&b=2")

  @Test
  fun openScreensComeBackInOrderOnTheirTab() {
    runComposeUiTest {
      launchApp(store)
      navController.navigateToTab(SavedRoute)
      navController.navigate(MostViewedRoute)
      navController.navigate(article)
      navController.navigate(browser)
      waitForIdle()
    }

    runComposeUiTest {
      launchApp(store)

      assertEquals(browser, navController.currentBackStackEntry?.toRoute<BrowserRoute>())
      navController.popBackStack()
      assertEquals(article, navController.currentBackStackEntry?.toRoute<ArticleRoute>())
      navController.popBackStack()
      assertTrue(navController.currentDestination!!.hasRoute<MostViewedRoute>())
      navController.popBackStack()
      assertTrue(navController.currentDestination!!.hasRoute<SavedRoute>())
    }
  }

  @Test
  fun closedScreensStayClosed() {
    runComposeUiTest {
      launchApp(store)
      navController.navigate(article)
      waitForIdle()
      navController.popBackStack()
      waitForIdle()
    }

    runComposeUiTest {
      launchApp(store)
      assertTrue(navController.currentDestination!!.hasRoute<HomeRoute>())
    }
  }

  @Test
  fun unreadableStateStartsOnTheFirstTab() = runComposeUiTest {
    launchApp(MemoryStore("""{"tab":"PODCASTS","opened":[]}"""))
    assertTrue(navController.currentDestination!!.hasRoute<HomeRoute>())
  }
}
