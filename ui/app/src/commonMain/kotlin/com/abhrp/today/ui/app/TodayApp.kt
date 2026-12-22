package com.abhrp.today.ui.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.BottomAppBar
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.abhrp.today.ui.article.ui.ArticleScreen
import com.abhrp.today.ui.browser.BrowserScreen
import com.abhrp.today.ui.core.navigation.AccountRoute
import com.abhrp.today.ui.core.navigation.ArticleRoute
import com.abhrp.today.ui.core.navigation.BrowserRoute
import com.abhrp.today.ui.core.navigation.HomeRoute
import com.abhrp.today.ui.core.navigation.LocalNewsRoute
import com.abhrp.today.ui.core.navigation.MostViewedRoute
import com.abhrp.today.ui.core.navigation.SavedRoute
import com.abhrp.today.ui.core.navigation.SearchRoute
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.app_name
import com.abhrp.today.ui.core.resources.coming_soon
import com.abhrp.today.ui.core.resources.navigate_up
import com.abhrp.today.ui.core.resources.tab_account
import com.abhrp.today.ui.core.resources.tab_home
import com.abhrp.today.ui.core.resources.tab_saved
import com.abhrp.today.ui.core.resources.tab_search
import com.abhrp.today.ui.core.theme.AppIcons
import com.abhrp.today.ui.core.theme.NewsAppTheme
import com.abhrp.today.ui.core.utils.rememberCurrentDate
import com.abhrp.today.ui.feed.ui.HomeScreen
import com.abhrp.today.ui.feed.ui.LocalNewsScreen
import com.abhrp.today.ui.feed.ui.MostViewedScreen
import com.abhrp.today.ui.saved.ui.SavedScreen
import com.abhrp.today.ui.search.ui.SearchScreen
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The whole app UI: theme, top bar, tabs and screens.
 *
 * @param screenStore keeps the open screens across launches, for platforms that do not restore
 *   saved instance state after ending the app.
 */
@Composable
fun TodayApp(screenStore: ScreenStore? = null) {
  // Last top-level tab visited; stays highlighted while an article or browser page is open.
  var selectedTab by rememberSaveable { mutableStateOf(TopLevelTab.HOME) }
  val navController: NavHostController = rememberNavController()
  var isBackButtonVisible by remember { mutableStateOf(false) }
  DisposableEffect(navController) {
    val listener = NavController.OnDestinationChangedListener { controller, destination, _ ->
      val tab = TopLevelTab.entries.firstOrNull { destination.hasRoute(it.route::class) }
      if (tab != null) selectedTab = tab
      isBackButtonVisible = tab == null && controller.previousBackStackEntry != null
    }
    navController.addOnDestinationChangedListener(listener)
    onDispose {
      navController.removeOnDestinationChangedListener(listener)
    }
  }
  if (screenStore != null) KeepOpenScreens(navController, screenStore)
  val navigationIcon: (@Composable () -> Unit)? =
    if (isBackButtonVisible) {
      {
        IconButton(onClick = { navController.popBackStack() }) {
          Icon(
            imageVector = AppIcons.ArrowBack,
            contentDescription = stringResource(Res.string.navigate_up),
          )
        }
      }
    } else {
      null
    }
  val currentDate by rememberCurrentDate()
  NewsAppTheme {
    val barBackgroundColor = MaterialTheme.colors.background
    val onBarBackgroundColor = MaterialTheme.colors.onBackground
    Scaffold(topBar = {
      TopAppBar(title = {
        Column {
          Text(
            text = stringResource(Res.string.app_name),
            color = onBarBackgroundColor,
            fontSize = 24.sp,
          )
          Text(
            text = currentDate,
            fontSize = 14.sp,
            color = onBarBackgroundColor.copy(
              alpha = 0.8f,
            ),
            modifier = Modifier.padding(horizontal = 4.dp)
          )
        }
      },
        backgroundColor = barBackgroundColor,
        elevation = 0.dp,
        navigationIcon = navigationIcon,
        modifier = Modifier
          .height(72.dp)
          .padding(0.dp))
    }, bottomBar = {
      BottomAppBar(
        elevation = 8.dp,
        backgroundColor = barBackgroundColor,
      ) {
        TopLevelTab.entries.forEach { tab ->
          BottomAppBarItem(
            icon = tab.icon,
            label = stringResource(tab.label),
            selected = selectedTab == tab,
          ) {
            if (tab == selectedTab) {
              navController.popBackStack(tab.route, inclusive = false)
            } else {
              navController.navigateToTab(tab.route)
            }
          }
        }
      }
    }) { contentPadding ->
      Box(modifier = Modifier.padding(contentPadding)) {
        NavHost(navController = navController, startDestination = HomeRoute) {
          composable<HomeRoute> {
            HomeScreen(navController)
          }
          composable<SearchRoute> { SearchScreen(navController) }
          composable<SavedRoute> {
            SavedScreen(navController)
          }
          composable<AccountRoute> { ComingSoon() }
          composable<MostViewedRoute> { MostViewedScreen(navController) }
          composable<LocalNewsRoute> { LocalNewsScreen(navController) }
          composable<ArticleRoute> {
            ArticleScreen(navController)
          }
          composable<BrowserRoute> { backStackEntry ->
            BrowserScreen(navHostController = navController, url = backStackEntry.toRoute<BrowserRoute>().url)
          }
        }
      }
    }
  }
}

@Composable
private fun RowScope.BottomAppBarItem(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  BottomNavigationItem(
    icon = {
      // Localized label for screen readers; the route is an internal id.
      Icon(icon, contentDescription = label)
    },
    selectedContentColor = MaterialTheme.colors.onBackground,
    unselectedContentColor = MaterialTheme.colors.onBackground.copy(alpha = 0.4f),
    selected = selected,
    onClick = onClick
  )
}

/** Bottom navigation tabs, in display order. */
internal enum class TopLevelTab(val route: Any, val icon: ImageVector, val label: StringResource) {
  HOME(HomeRoute, AppIcons.Home, Res.string.tab_home),
  SEARCH(SearchRoute, AppIcons.Search, Res.string.tab_search),
  SAVED(SavedRoute, AppIcons.Bookmark, Res.string.tab_saved),
  ACCOUNT(AccountRoute, AppIcons.AccountCircle, Res.string.tab_account),
}

/** Standard bottom-nav behaviour: one copy of each tab, per-tab state saved and restored. */
internal fun NavHostController.navigateToTab(route: Any) {
  navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
  }
}

@Composable
private fun ComingSoon() {
  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Text(
      text = stringResource(Res.string.coming_soon),
      style = MaterialTheme.typography.h6,
      color = MaterialTheme.colors.onBackground,
    )
  }
}
