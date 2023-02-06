package com.abhrp.today.android.ui

import android.os.Bundle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.BottomAppBar
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.sharp.AccountCircle
import androidx.compose.material.icons.sharp.Home
import androidx.compose.material.icons.sharp.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.abhrp.today.android.article.ui.ArticleScreen
import com.abhrp.today.android.core.components.theme.NewsAppTheme
import com.abhrp.today.android.core.entities.FeedNavigationItem
import com.abhrp.today.android.feed.ui.HomeScreen
import com.abhrp.today.android.navigation.AppRoutes
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.common.utils.AppDateFormatter

@Composable
fun NewsApp() {
  var selectedState = remember {
    AppRoutes.Home
  }
  NewsAppTheme(
    useDarkTheme = isSystemInDarkTheme()
  ) {
    val barBackgroundColor = MaterialTheme.colors.background
    val onBarBackgroundColor = MaterialTheme.colors.onBackground
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Column {
              Text(
                text = "Today",
                color = onBarBackgroundColor,
                fontSize = 24.sp,
              )
              Text(
                text = AppDateFormatter.getCurrentFormattedDate(),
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
          modifier = Modifier
            .height(72.dp)
            .padding(0.dp)
        )
      },
      bottomBar = {
        BottomAppBar(
          elevation = 8.dp,
          backgroundColor = barBackgroundColor,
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
            icon = Icons.Filled.Bookmark,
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
            HomeScreen(
              onNavigateToArticle = { item ->
                AppLogger.d("Navigation Item $item")
                navController.currentBackStackEntry?.arguments?.apply {
                  putParcelable("item", item)
                }
                navController.navigate(AppRoutes.Article.name)
              }
            )
          }
          composable(AppRoutes.Article.name) { backStackEntry ->
            val item = backStackEntry.arguments?.getParcelable<FeedNavigationItem>("item")
            AppLogger.d("Navigation Item Parcelable $item")
            ArticleScreen(item)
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
    selectedContentColor = MaterialTheme.colors.onBackground,
    unselectedContentColor = MaterialTheme.colors.onBackground.copy(alpha = 0.4f),
    selected = selectedState == appRoute,
    onClick = onClick
  )
}