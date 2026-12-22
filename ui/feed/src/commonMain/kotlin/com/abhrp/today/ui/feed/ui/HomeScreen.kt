package com.abhrp.today.ui.feed.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.paging.compose.collectAsLazyPagingItems
import com.abhrp.today.ui.feed.presentation.FeedViewModel
import com.abhrp.today.ui.stories.PagedStories
import com.abhrp.today.ui.stories.SectionFilter
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(navHostController: NavHostController) = HomeScreen(navHostController, koinViewModel())

@Composable
internal fun HomeScreen(navHostController: NavHostController, viewModel: FeedViewModel) {
  val feed by viewModel.feed.collectAsState()
  val sections by viewModel.sections.collectAsState()
  // Each section keeps its own scroll position.
  val lists = rememberSaveableStateHolder()
  Column(modifier = Modifier.fillMaxSize()) {
    SectionFilter(sections, selectedId = feed.sectionId, onSelect = viewModel::selectSection)
    lists.SaveableStateProvider(feed.sectionId ?: "all sections") {
      PagedStories(
        items = feed.stories.collectAsLazyPagingItems(),
        navHostController = navHostController,
        onRefresh = viewModel::refresh,
      )
    }
  }
}
