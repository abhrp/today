package com.abhrp.today.android.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.abhrp.today.android.core.components.theme.NewsAppTheme
import com.abhrp.today.android.feed.ui.FeedScreen
import com.abhrp.today.android.navigation.AppRoutes

@Composable
fun NewsApp() {
  NewsAppTheme(
    useDarkTheme = isSystemInDarkTheme()
  ) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = AppRoutes.Feed.name) {
      composable(AppRoutes.Feed.name) {
        FeedScreen()
      }
    }
  }
}