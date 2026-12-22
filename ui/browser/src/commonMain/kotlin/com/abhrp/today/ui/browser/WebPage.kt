package com.abhrp.today.ui.browser

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The platform web view showing [url]. It only navigates to pages LinkPolicy allows in the app;
 * a tap on a link to any other page goes to [openExternally].
 */
@Composable
internal expect fun WebPage(
  url: String,
  state: BrowserState,
  openExternally: (String) -> Unit,
  modifier: Modifier,
)
