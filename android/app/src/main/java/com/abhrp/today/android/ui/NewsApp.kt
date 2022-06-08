package com.abhrp.today.android.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.BottomAppBar
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.AccountCircle
import androidx.compose.material.icons.sharp.Download
import androidx.compose.material.icons.sharp.Home
import androidx.compose.material.icons.sharp.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.abhrp.today.android.core.components.theme.NewsAppTheme
import com.abhrp.today.android.feed.ui.HomeScreen
import com.abhrp.today.android.navigation.AppRoutes

@Composable
fun NewsApp() {
  var selectedState = remember {
    AppRoutes.Home
  }
  NewsAppTheme(
    useDarkTheme = isSystemInDarkTheme()
  ) {
    val primaryColor = MaterialTheme.colors.primary
    val onPrimaryColor = MaterialTheme.colors.onPrimary
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = "Today",
              color = onPrimaryColor
            )
          },
          backgroundColor = primaryColor,
          elevation = 8.dp
        )
      },
      bottomBar = {
        BottomAppBar(
          elevation = 8.dp,
          backgroundColor = primaryColor,
        ) {
          BottomAppBarItem(
            icon = Icons.Sharp.Home,
            appRoute = AppRoutes.Home,
            selectedState = selectedState
          ) {
            selectedState = AppRoutes.Home
          }
          BottomAppBarItem(
            icon = Icons.Sharp.Search,
            appRoute = AppRoutes.Search,
            selectedState = selectedState
          ) {
            selectedState = AppRoutes.Search
          }
          BottomAppBarItem(
            icon = Icons.Sharp.Download,
            appRoute = AppRoutes.Saved,
            selectedState = selectedState
          ) {
            selectedState = AppRoutes.Saved
          }
          BottomAppBarItem(
            icon = Icons.Sharp.AccountCircle,
            appRoute = AppRoutes.Account,
            selectedState = selectedState
          ) {
            selectedState = AppRoutes.Account
          }
        }
      }
    ) { contentPadding ->
      Box(modifier = Modifier.padding(contentPadding)) {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = AppRoutes.Home.name) {
          composable(AppRoutes.Home.name) {
            HomeScreen()
          }
        }
      }
    }
  }
}

@Composable
fun RowScope.BottomAppBarItem(
  icon: ImageVector,
  appRoute: AppRoutes,
  selectedState: AppRoutes,
  onClick: () -> Unit
) {
  BottomNavigationItem(
    icon = {
      Icon(icon, appRoute.name)
    },
    selectedContentColor = MaterialTheme.colors.onPrimary,
    unselectedContentColor = MaterialTheme.colors.onPrimary.copy(alpha = 0.4f),
    selected = selectedState == appRoute,
    onClick = onClick
  )
}