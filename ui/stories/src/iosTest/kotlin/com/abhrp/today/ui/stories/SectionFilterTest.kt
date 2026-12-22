package com.abhrp.today.ui.stories

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.runComposeUiTest
import com.abhrp.today.domain.model.Section
import com.abhrp.today.ui.core.theme.NewsAppTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SectionFilterTest {
  private val sections = listOf(Section("books", "Books"), Section("science", "Science"), Section("world", "World"))
  private var selected by mutableStateOf<String?>(null)

  @Test
  fun sectionPickedFromTheFullListGetsAChip() = runComposeUiTest {
    setContent { NewsAppTheme { SectionFilter(sections, selected, onSelect = { selected = it }) } }
    onNodeWithText("All").assertIsSelected()

    onNodeWithTag("sections").performScrollToNode(hasText("More"))
    onNodeWithText("More").performClick()
    onNodeWithText("Books").performClick()
    waitForIdle()

    assertEquals("books", selected)
    onNodeWithTag("sections").performScrollToNode(hasText("Books"))
    onNodeWithText("Books").assertIsSelected()
  }

  @Test
  fun mainSectionsKeepTheirOrder() {
    assertEquals(listOf("world", "science"), chipSections(sections, selectedId = "science").map { it.id })
  }
}
