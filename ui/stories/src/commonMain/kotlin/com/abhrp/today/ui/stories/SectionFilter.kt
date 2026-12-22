package com.abhrp.today.ui.stories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.abhrp.today.domain.model.Section
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.section_all
import com.abhrp.today.ui.core.resources.section_more
import com.abhrp.today.ui.core.views.ChoiceChip
import org.jetbrains.compose.resources.stringResource

// The server lists some 80 sections, many of them small; these get a chip of their own.
private val mainSections =
  listOf("world", "uk-news", "politics", "business", "technology", "sport", "culture", "science")

/** The sections with their own chip, plus the selected one if it was picked from the full list. */
internal fun chipSections(sections: List<Section>, selectedId: String?): List<Section> {
  val main = mainSections.mapNotNull { id -> sections.find { it.id == id } }
  val selected = sections.find { it.id == selectedId }
  return if (selected == null || selected in main) main else listOf(selected) + main
}

/**
 * Chips to narrow a list of stories to one section. Null stands for all sections. Shows nothing
 * until [sections] are known.
 */
@Composable
fun SectionFilter(
  sections: List<Section>,
  selectedId: String?,
  onSelect: (sectionId: String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (sections.isEmpty()) return
  var choosing by rememberSaveable { mutableStateOf(false) }
  LazyRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
    modifier = modifier.fillMaxWidth().selectableGroup().testTag("sections"),
  ) {
    item(key = "all") {
      ChoiceChip(stringResource(Res.string.section_all), selected = selectedId == null, onSelect = { onSelect(null) })
    }
    items(chipSections(sections, selectedId), key = { "section ${it.id}" }) { section ->
      ChoiceChip(section.title, selected = section.id == selectedId, onSelect = { onSelect(section.id) })
    }
    item(key = "more") {
      TextButton(onClick = { choosing = true }) { Text(stringResource(Res.string.section_more)) }
    }
  }
  if (choosing) {
    SectionDialog(
      sections = sections,
      onSelect = {
        choosing = false
        onSelect(it.id)
      },
      onDismiss = { choosing = false },
    )
  }
}

@Composable
private fun SectionDialog(sections: List<Section>, onSelect: (Section) -> Unit, onDismiss: () -> Unit) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp)) {
      LazyColumn(contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.testTag("sections.all")) {
        items(sections, key = { it.id }) { section ->
          Text(
            text = section.title,
            style = MaterialTheme.typography.body1,
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSelect(section) }
              .padding(horizontal = 24.dp, vertical = 12.dp),
          )
        }
      }
    }
  }
}
