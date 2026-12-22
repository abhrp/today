package com.abhrp.today.ui.feed.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.abhrp.today.ui.core.errors.message
import com.abhrp.today.ui.core.resource.ViewState
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.failure_message
import com.abhrp.today.ui.core.resources.most_viewed
import com.abhrp.today.ui.core.views.ErrorView
import com.abhrp.today.ui.core.views.ProgressLoader
import com.abhrp.today.ui.feed.presentation.MostViewedViewModel
import com.abhrp.today.ui.stories.StoryRow
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MostViewedScreen(navHostController: NavHostController) {
  val viewModel = koinViewModel<MostViewedViewModel>()
  val state by viewModel.state.collectAsState()
  when (val current = state) {
    ViewState.Loading -> ProgressLoader(modifier = Modifier.fillMaxSize())
    is ViewState.Error -> ErrorView(
      error = stringResource(Res.string.failure_message, current.error.message()),
      onRetry = viewModel::load,
    )
    is ViewState.Success -> LazyColumn(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      item(key = "title") {
        Text(
          text = stringResource(Res.string.most_viewed),
          style = MaterialTheme.typography.h6,
          color = MaterialTheme.colors.onBackground,
          modifier = Modifier.semantics { heading() },
        )
      }
      itemsIndexed(current.data, key = { _, story -> story.articleId }) { index, story ->
        StoryRow(story, isLast = index == current.data.lastIndex, navHostController = navHostController)
      }
    }
  }
}
