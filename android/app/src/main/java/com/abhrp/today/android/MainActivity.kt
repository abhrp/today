package com.abhrp.today.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.compiler.plugins.kotlin.EmptyFunctionMetrics.composable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.abhrp.today.android.feed.ui.FeedScreen
import com.abhrp.today.android.navigation.AppRoutes.Feed
import com.abhrp.today.android.ui.NewsAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NewsAppTheme(
                useDarkTheme = true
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
