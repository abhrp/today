package com.abhrp.today.android.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.sharp.AccountCircle
import androidx.compose.material.icons.sharp.Home
import androidx.compose.material.icons.sharp.Search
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.abhrp.today.android.R
import com.abhrp.today.android.article.ui.ArticleScreen
import com.abhrp.today.android.browser.BrowserView
import com.abhrp.today.android.core.components.theme.NewsAppTheme
import com.abhrp.today.android.core.navigation.AccountRoute
import com.abhrp.today.android.core.navigation.ArticleRoute
import com.abhrp.today.android.core.navigation.BrowserRoute
import com.abhrp.today.android.core.navigation.HomeRoute
import com.abhrp.today.android.core.navigation.SavedRoute
import com.abhrp.today.android.core.navigation.SearchRoute
import com.abhrp.today.android.feed.ui.HomeScreen
import com.abhrp.today.android.saved.ui.SavedScreen
import com.abhrp.today.android.core.components.utils.rememberCurrentDate

@Composable
fun NewsApp() {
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
  val navigationIcon: (@Composable () -> Unit)? =
    if (isBackButtonVisible) {
      {
        IconButton(onClick = { navController.popBackStack() }) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(id = R.string.navigate_up),
          )
        }
      }
    } else {
      null
    }
  val currentDate by rememberCurrentDate()
  NewsAppTheme(
    useDarkTheme = isSystemInDarkTheme()
  ) {
    val barBackgroundColor = MaterialTheme.colors.background
    val onBarBackgroundColor = MaterialTheme.colors.onBackground
    Scaffold(topBar = {
      TopAppBar(title = {
        Column {
          Text(
            text = stringResource(id = R.string.app_name),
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
            label = stringResource(id = tab.label),
            selected = selectedTab == tab,
          ) {
            navController.navigateToTab(tab.route)
          }
        }
      }
    }) { contentPadding ->
      Box(modifier = Modifier.padding(contentPadding)) {
        NavHost(navController = navController, startDestination = HomeRoute) {
          composable<HomeRoute> {
            HomeScreen(navController)
          }
          composable<SearchRoute> { ComingSoon() }
          composable<SavedRoute> {
            SavedScreen(navController)
          }
          composable<AccountRoute> { ComingSoon() }
          composable<ArticleRoute> {
            ArticleScreen(navController)
          }
          composable<BrowserRoute> { backStackEntry ->
            BrowserView(navHostController = navController, url = backStackEntry.toRoute<BrowserRoute>().url)
          }
        }
      }
    }
  }
}

@Composable
fun RowScope.BottomAppBarItem(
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
private enum class TopLevelTab(val route: Any, val icon: ImageVector, @StringRes val label: Int) {
  HOME(HomeRoute, Icons.Sharp.Home, R.string.tab_home),
  SEARCH(SearchRoute, Icons.Sharp.Search, R.string.tab_search),
  SAVED(SavedRoute, Icons.Filled.Bookmark, R.string.tab_saved),
  ACCOUNT(AccountRoute, Icons.Sharp.AccountCircle, R.string.tab_account),
}

/** Standard bottom-nav behaviour: one copy of each tab, per-tab state saved and restored. */
private fun NavHostController.navigateToTab(route: Any) {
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
      text = stringResource(id = R.string.coming_soon),
      style = MaterialTheme.typography.h6,
      color = MaterialTheme.colors.onBackground,
    )
  }
}
