package com.abhrp.today.android.ui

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
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.abhrp.today.android.R
import com.abhrp.today.android.article.ui.ArticleScreen
import com.abhrp.today.android.browser.BrowserView
import com.abhrp.today.android.core.components.theme.NewsAppTheme
import com.abhrp.today.android.core.navigation.AppRoutes.ACCOUNT
import com.abhrp.today.android.core.navigation.AppRoutes.ARTICLE
import com.abhrp.today.android.core.navigation.AppRoutes.BROWSER
import com.abhrp.today.android.core.navigation.AppRoutes.HOME
import com.abhrp.today.android.core.navigation.AppRoutes.SAVED
import com.abhrp.today.android.core.navigation.AppRoutes.SEARCH
import com.abhrp.today.android.core.navigation.NavParams
import com.abhrp.today.android.feed.ui.HomeScreen
import com.abhrp.today.android.core.components.utils.rememberCurrentDate

@Composable
fun NewsApp() {
  // Last top-level tab visited; stays highlighted while an article or browser page is open.
  var selectedTab by rememberSaveable { mutableStateOf(HOME) }
  val navController: NavHostController = rememberNavController()
  var isBackButtonVisible by remember { mutableStateOf(false) }
  DisposableEffect(navController) {
    val listener = NavController.OnDestinationChangedListener { controller, destination, _ ->
      val isTopLevel = destination.route in TOP_LEVEL_ROUTES
      if (isTopLevel) selectedTab = destination.route!!
      isBackButtonVisible = !isTopLevel && controller.previousBackStackEntry != null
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
        BottomAppBarItem(
          icon = Icons.Sharp.Home,
          label = stringResource(id = R.string.tab_home),
          appRoute = HOME,
          selectedState = selectedTab,
        ) {
          navController.navigateToTab(HOME)
        }
        BottomAppBarItem(
          icon = Icons.Sharp.Search,
          label = stringResource(id = R.string.tab_search),
          appRoute = SEARCH,
          selectedState = selectedTab,
        ) {
          navController.navigateToTab(SEARCH)
        }
        BottomAppBarItem(
          icon = Icons.Filled.Bookmark,
          label = stringResource(id = R.string.tab_saved),
          appRoute = SAVED,
          selectedState = selectedTab,
        ) {
          navController.navigateToTab(SAVED)
        }
        BottomAppBarItem(
          icon = Icons.Sharp.AccountCircle,
          label = stringResource(id = R.string.tab_account),
          appRoute = ACCOUNT,
          selectedState = selectedTab,
        ) {
          navController.navigateToTab(ACCOUNT)
        }
      }
    }) { contentPadding ->
      Box(modifier = Modifier.padding(contentPadding)) {
        NavHost(navController = navController, startDestination = HOME) {
          composable(HOME) {
            HomeScreen(navController)
          }
          composable(SEARCH) { ComingSoon() }
          composable(SAVED) { ComingSoon() }
          composable(ACCOUNT) { ComingSoon() }
          composable(ARTICLE) {
            ArticleScreen(navController)
          }
          composable(BROWSER) { backStackEntry ->
            val url = backStackEntry.arguments?.getString(NavParams.URL)
            if (url != null) {
              BrowserView(navHostController = navController, url = url)
            }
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
  appRoute: String,
  selectedState: String,
  onClick: () -> Unit,
) {
  BottomNavigationItem(
    icon = {
      // Localized label for screen readers; the route is an internal id.
      Icon(icon, contentDescription = label)
    },
    selectedContentColor = MaterialTheme.colors.onBackground,
    unselectedContentColor = MaterialTheme.colors.onBackground.copy(alpha = 0.4f),
    selected = selectedState == appRoute,
    onClick = onClick
  )
}

private val TOP_LEVEL_ROUTES = setOf(HOME, SEARCH, SAVED, ACCOUNT)

/** Standard bottom-nav behaviour: one copy of each tab, per-tab state saved and restored. */
private fun NavHostController.navigateToTab(route: String) {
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
