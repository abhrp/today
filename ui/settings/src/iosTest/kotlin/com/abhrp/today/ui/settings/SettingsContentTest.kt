package com.abhrp.today.ui.settings

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.ui.core.theme.NewsAppTheme
import com.abhrp.today.ui.settings.presentation.SettingsState
import com.abhrp.today.ui.settings.ui.SettingsContent
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SettingsContentTest {
  @Test
  fun rowsReportWhatWasTapped() = runComposeUiTest {
    val calls = mutableListOf<Any>()
    setContent {
      NewsAppTheme {
        SettingsContent(
          state = SettingsState(Edition.UK, isLocalNewsOn = false, needsLocation = true),
          onSelectEdition = { calls += it },
          onLocalNewsChange = { calls += it },
          onOpenSystemSettings = { calls += "system" },
        )
      }
    }

    onNodeWithText("UK").assertIsSelected()
    onNodeWithText("Australia").performClick()
    onNodeWithTag("settings.localNews").assertIsOff().performClick()
    onNodeWithText("Open system settings").performClick()

    assertEquals(listOf<Any>(Edition.AU, true, "system"), calls)
  }
}
