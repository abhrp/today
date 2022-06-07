package com.abhrp.today.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.abhrp.today.android.core.components.theme.NewsAppTheme
import com.abhrp.today.android.feed.ui.FeedScreen
import com.abhrp.today.android.navigation.AppRoutes.Feed
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NewsAppTheme(
                useDarkTheme = isSystemInDarkTheme()
            ) {
                NewsApp()
            }
        }
    }

    @Composable
    fun NewsApp() {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = Feed.name) {
            composable(Feed.name) {
                FeedScreen()
            }
        }
    }
}
