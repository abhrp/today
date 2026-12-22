package com.abhrp.today.ui.browser

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** What the platform web view reports, and the commands it accepts. */
@Stable
internal class BrowserState(initialUrl: String) {
  var url by mutableStateOf(initialUrl)
  var title by mutableStateOf("")
  /** From 0 to 1; 1 once the page has loaded. */
  var progress by mutableStateOf(0f)
  var canGoBack by mutableStateOf(false)
  var canGoForward by mutableStateOf(false)

  /** Set by the web view while it is on screen. */
  var goBack: () -> Unit = {}
  var goForward: () -> Unit = {}
}
