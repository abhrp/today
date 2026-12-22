package com.abhrp.today.ui.core.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** One of several choices, of which one is selected. */
@Composable
fun ChoiceChip(label: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier = Modifier) {
  val colors = MaterialTheme.colors
  Surface(
    shape = CircleShape,
    color = if (selected) colors.primary else colors.background,
    contentColor = if (selected) colors.onPrimary else colors.onBackground,
    border = BorderStroke(1.dp, if (selected) colors.primary else colors.onBackground.copy(alpha = 0.3f)),
    modifier = modifier
      .clip(CircleShape)
      .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.body2,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
    )
  }
}
