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
import com.abhrp.today.domain.model.TopStories
import com.abhrp.today.ui.core.navigation.LocalNewsRoute
import com.abhrp.today.ui.core.navigation.MostViewedRoute
import com.abhrp.today.ui.core.navigation.navigateToArticle
import com.abhrp.today.ui.core.permission.rememberLocationPermissionRequest
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.editors_picks
import com.abhrp.today.ui.core.resources.most_viewed
import com.abhrp.today.ui.feed.presentation.FeedViewModel
import com.abhrp.today.ui.stories.PagedStories
import com.abhrp.today.ui.stories.SectionFilter
import com.abhrp.today.ui.stories.StoryCarousel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(navHostController: NavHostController) = HomeScreen(navHostController, koinViewModel())

@Composable
internal fun HomeScreen(navHostController: NavHostController, viewModel: FeedViewModel) {
  val feed by viewModel.feed.collectAsState()
  val localNews by viewModel.localNews.collectAsState()
  val requestLocation = rememberLocationPermissionRequest(viewModel::onLocationAnswer)
  val topStories by viewModel.topStories.collectAsState()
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
        header = {
          if (feed.sectionId == null) {
            Column {
              EditorsPicks(topStories, navHostController)
              LocalNewsHeader(
                state = localNews,
                onAccept = requestLocation,
                onDecline = viewModel::declineLocalNews,
                onOpen = { navHostController.navigateToArticle(articleId = it.articleId) },
                onSeeAll = { navHostController.navigate(LocalNewsRoute) },
              )
            }
          }
        },
      )
    }
  }
}

@Composable
private fun EditorsPicks(topStories: TopStories?, navHostController: NavHostController) {
  if (topStories == null || topStories.editorsPicks.isEmpty()) return
  StoryCarousel(
    title = stringResource(Res.string.editors_picks),
    stories = topStories.editorsPicks,
    onOpen = { navHostController.navigateToArticle(articleId = it.articleId) },
    actionLabel = stringResource(Res.string.most_viewed),
    onAction = { navHostController.navigate(MostViewedRoute) },
  )
}
