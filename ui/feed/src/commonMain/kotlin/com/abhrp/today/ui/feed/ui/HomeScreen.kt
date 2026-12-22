package com.abhrp.today.ui.feed.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.paging.compose.collectAsLazyPagingItems
import com.abhrp.today.ui.feed.presentation.FeedViewModel
import com.abhrp.today.ui.stories.PagedStories
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(navHostController: NavHostController) {
  val viewModel = koinViewModel<FeedViewModel>()
  PagedStories(viewModel.newsItems.collectAsLazyPagingItems(), navHostController)
}
