package com.abhrp.today.ui.browser

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.ContentAlpha
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.abhrp.today.common.links.LinkPolicy
import com.abhrp.today.ui.core.links.rememberExternalLinkOpener
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.browser_back
import com.abhrp.today.ui.core.resources.browser_forward
import com.abhrp.today.ui.core.resources.browser_open_externally
import com.abhrp.today.ui.core.theme.AppIcons
import org.jetbrains.compose.resources.stringResource

/** In-app browser for the pages [LinkPolicy] allows; anything else opens outside the app. */
@Composable
fun BrowserScreen(navHostController: NavHostController, url: String) {
  val openExternally = rememberExternalLinkOpener()
  if (!LinkPolicy.isInAppBrowsable(url)) {
    // Not for the web view: open it outside the app and leave this empty destination.
    LaunchedEffect(url) {
      openExternally(url)
      navHostController.popBackStack()
    }
    return
  }
  val state = remember(url) { BrowserState(url) }
  Column(modifier = Modifier.fillMaxSize()) {
    Box(modifier = Modifier.weight(1f)) {
      WebPage(url = url, state = state, openExternally = openExternally, modifier = Modifier.fillMaxSize())
      if (state.progress < 1f) {
        LinearProgressIndicator(progress = state.progress, modifier = Modifier.fillMaxWidth())
      }
    }
    BrowserToolbar(state = state, openExternally = openExternally)
  }
}

@Composable
internal fun BrowserToolbar(state: BrowserState, openExternally: (String) -> Unit) {
  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
    ToolbarButton(AppIcons.ArrowBack, stringResource(Res.string.browser_back), state.canGoBack) { state.goBack() }
    ToolbarButton(AppIcons.ArrowForward, stringResource(Res.string.browser_forward), state.canGoForward) {
      state.goForward()
    }
    Text(
      text = state.title,
      style = MaterialTheme.typography.caption,
      color = MaterialTheme.colors.onBackground,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
      modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
    )
    // The page on screen now, which may not be the one first opened.
    ToolbarButton(AppIcons.OpenInBrowser, stringResource(Res.string.browser_open_externally)) {
      openExternally(state.url)
    }
  }
}

@Composable
private fun ToolbarButton(icon: ImageVector, label: String, enabled: Boolean = true, onClick: () -> Unit) {
  IconButton(onClick = onClick, enabled = enabled) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = MaterialTheme.colors.onBackground.copy(alpha = if (enabled) 1f else ContentAlpha.disabled),
    )
  }
}
