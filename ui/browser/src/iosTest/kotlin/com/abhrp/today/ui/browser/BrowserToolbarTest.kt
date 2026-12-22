package com.abhrp.today.ui.browser

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.abhrp.today.ui.core.theme.NewsAppTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class BrowserToolbarTest {
  private val opened = mutableListOf<String>()
  private val state = BrowserState("https://www.theguardian.com/uk")

  @Test
  fun buttonsFollowTheHistoryAndOpenTheCurrentPage() = runComposeUiTest {
    var wentBack = 0
    state.goBack = { wentBack++ }
    setContent { NewsAppTheme { BrowserToolbar(state) { opened += it } } }
    onNodeWithContentDescription("Back").assertIsNotEnabled()

    state.canGoBack = true
    state.url = "https://www.theguardian.com/world"

    onNodeWithContentDescription("Back").assertIsEnabled().performClick()
    onNodeWithContentDescription("Forward").assertIsNotEnabled()
    onNodeWithContentDescription("Open in browser").performClick()
    assertEquals(1, wentBack)
    assertEquals(listOf("https://www.theguardian.com/world"), opened)
  }
}
