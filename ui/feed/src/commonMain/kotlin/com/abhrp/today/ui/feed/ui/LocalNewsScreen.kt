package com.abhrp.today.ui.feed.ui

import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.navigation.NavHostController
import androidx.paging.compose.collectAsLazyPagingItems
import com.abhrp.today.ui.feed.presentation.LocalNewsViewModel
import com.abhrp.today.ui.stories.PagedStories
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LocalNewsScreen(navHostController: NavHostController) {
  val viewModel = koinViewModel<LocalNewsViewModel>()
  val news by viewModel.news.collectAsState()
  PagedStories(
    items = viewModel.stories.collectAsLazyPagingItems(),
    navHostController = navHostController,
    header = {
      news?.let {
        Text(
          text = localNewsTitle(it),
          style = MaterialTheme.typography.h6,
          color = MaterialTheme.colors.onBackground,
          modifier = Modifier.semantics { heading() },
        )
      }
    },
  )
}
