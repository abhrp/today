package com.abhrp.today.android.saved.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.SnackbarDuration
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.SnackbarResult
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.abhrp.today.android.saved.presentation.SavedViewModel
import com.abhrp.today.domain.model.SavedArticle
import com.abhrp.today.ui.core.errors.message
import com.abhrp.today.ui.core.navigation.navigateToArticle
import com.abhrp.today.ui.core.resource.ViewState
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.failure_message
import com.abhrp.today.ui.core.resources.remove_saved_article
import com.abhrp.today.ui.core.resources.saved_at
import com.abhrp.today.ui.core.resources.saved_empty_message
import com.abhrp.today.ui.core.resources.saved_empty_title
import com.abhrp.today.ui.core.resources.saved_removed
import com.abhrp.today.ui.core.resources.undo
import com.abhrp.today.ui.core.theme.AppIcons
import com.abhrp.today.ui.core.utils.elapsedTime
import com.abhrp.today.ui.core.views.Divider
import com.abhrp.today.ui.core.views.ErrorView
import com.abhrp.today.ui.core.views.NewsThumbnailWithTag
import com.abhrp.today.ui.core.views.ProgressLoader
import kotlin.time.Instant
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SavedScreen(
  navHostController: NavHostController,
  viewModel: SavedViewModel = koinViewModel(),
) {
  val state by viewModel.state.collectAsState()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val removedMessage = stringResource(Res.string.saved_removed)
  val undoLabel = stringResource(Res.string.undo)

  Box(modifier = Modifier.fillMaxSize()) {
    when (val current = state) {
      ViewState.Loading -> ProgressLoader(modifier = Modifier.fillMaxSize())
      is ViewState.Error -> ErrorView(
        error = stringResource(Res.string.failure_message, current.error.message()),
      )
      is ViewState.Success -> if (current.data.isEmpty()) {
        SavedEmpty()
      } else {
        SavedList(
          items = current.data,
          // Opened by article id: the saved copy is in the cache, so it opens offline too.
          onOpen = { navHostController.navigateToArticle(articleId = it.article.id) },
          onRemove = { saved ->
            viewModel.remove(saved)
            scope.launch {
              // A second removal replaces the first message; its undo would no longer be visible.
              snackbarHostState.currentSnackbarData?.dismiss()
              val result = snackbarHostState.showSnackbar(
                message = removedMessage,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short,
              )
              if (result == SnackbarResult.ActionPerformed) viewModel.undoRemove(saved)
            }
          },
        )
      }
    }
    SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
  }
}

@Composable
private fun SavedList(
  items: List<SavedArticle>,
  onOpen: (SavedArticle) -> Unit,
  onRemove: (SavedArticle) -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    itemsIndexed(items, key = { _, saved -> saved.article.id }) { index, saved ->
      SavedArticleRow(saved = saved, onOpen = { onOpen(saved) }, onRemove = { onRemove(saved) })
      if (index < items.lastIndex) {
        Divider(
          thickness = 1.dp,
          color = MaterialTheme.colors.onBackground.copy(alpha = 0.2f),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun SavedArticleRow(saved: SavedArticle, onOpen: () -> Unit, onRemove: () -> Unit) {
  val article = saved.article
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onOpen)
      .padding(vertical = 12.dp),
  ) {
    NewsThumbnailWithTag(
      imageUrl = article.imageUrl,
      aspectRatio = 4f / 3f,
      imageShape = RoundedCornerShape(8.dp),
      modifier = Modifier.width(104.dp),
    )
    Column(
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 12.dp),
    ) {
      Text(
        text = article.sectionName,
        style = MaterialTheme.typography.caption,
        color = MaterialTheme.colors.primary,
      )
      Text(
        text = article.title,
        style = MaterialTheme.typography.body1,
        color = MaterialTheme.colors.onBackground,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(vertical = 2.dp),
      )
      // Bookmarks made before save times were recorded have none to show.
      if (saved.savedAt > Instant.fromEpochMilliseconds(0)) {
        Text(
          text = stringResource(Res.string.saved_at, elapsedTime(instant = saved.savedAt)),
          style = MaterialTheme.typography.caption,
          color = MaterialTheme.colors.onSurface.copy(alpha = 0.8f),
        )
      }
    }
    IconButton(onClick = onRemove) {
      Icon(
        imageVector = AppIcons.Bookmark,
        contentDescription = stringResource(Res.string.remove_saved_article),
        tint = MaterialTheme.colors.primary,
      )
    }
  }
}

@Composable
private fun SavedEmpty() {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 32.dp),
  ) {
    Icon(
      imageVector = AppIcons.BookmarkBorder,
      contentDescription = null,
      tint = MaterialTheme.colors.onBackground.copy(alpha = 0.4f),
      modifier = Modifier.size(64.dp),
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = stringResource(Res.string.saved_empty_title),
      style = MaterialTheme.typography.h6,
      color = MaterialTheme.colors.onBackground,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(Res.string.saved_empty_message),
      style = MaterialTheme.typography.body2,
      color = MaterialTheme.colors.onBackground.copy(alpha = 0.8f),
      textAlign = TextAlign.Center,
    )
  }
}
