package com.abhrp.today.ui.settings.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.MaterialTheme
import androidx.compose.material.RadioButton
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.ui.core.links.rememberAppSettingsOpener
import com.abhrp.today.ui.core.permission.rememberLocationPermissionRequest
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.edition_au
import com.abhrp.today.ui.core.resources.edition_europe
import com.abhrp.today.ui.core.resources.edition_international
import com.abhrp.today.ui.core.resources.edition_uk
import com.abhrp.today.ui.core.resources.edition_us
import com.abhrp.today.ui.core.resources.settings_edition
import com.abhrp.today.ui.core.resources.settings_edition_hint
import com.abhrp.today.ui.core.resources.settings_local
import com.abhrp.today.ui.core.resources.settings_local_hint
import com.abhrp.today.ui.core.resources.settings_location_needed
import com.abhrp.today.ui.core.resources.settings_open_system
import com.abhrp.today.ui.settings.presentation.SettingsState
import com.abhrp.today.ui.settings.presentation.SettingsViewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen() {
  val viewModel = koinViewModel<SettingsViewModel>()
  LifecycleResumeEffect(viewModel) {
    viewModel.checkLocationPermission()
    onPauseOrDispose {}
  }
  val state by viewModel.state.collectAsState()
  val requestLocation = rememberLocationPermissionRequest(viewModel::onLocationAnswer)
  state?.let {
    SettingsContent(
      state = it,
      onSelectEdition = viewModel::selectEdition,
      onLocalNewsChange = { turnOn -> if (turnOn) requestLocation() else viewModel.turnLocalNewsOff() },
      onOpenSystemSettings = rememberAppSettingsOpener(),
    )
  }
}

@Composable
internal fun SettingsContent(
  state: SettingsState,
  onSelectEdition: (Edition) -> Unit,
  onLocalNewsChange: (turnOn: Boolean) -> Unit,
  onOpenSystemSettings: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .toggleable(value = state.isLocalNewsOn, role = Role.Switch, onValueChange = onLocalNewsChange)
        .testTag("settings.localNews"),
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
        Text(
          text = stringResource(Res.string.settings_local),
          style = MaterialTheme.typography.h6,
          color = MaterialTheme.colors.onBackground,
        )
        Hint(stringResource(Res.string.settings_local_hint))
      }
      // The whole row is the switch.
      Switch(
        checked = state.isLocalNewsOn,
        onCheckedChange = null,
        colors = SwitchDefaults.colors(
          checkedThumbColor = MaterialTheme.colors.primary,
          // The default is the surface colour, which cannot be seen in the dark theme.
          uncheckedThumbColor = MaterialTheme.colors.onSurface.copy(alpha = 0.6f).compositeOver(MaterialTheme.colors.surface),
        ),
      )
    }
    if (state.needsLocation) {
      Hint(stringResource(Res.string.settings_location_needed), Modifier.padding(top = 8.dp))
      TextButton(onClick = onOpenSystemSettings) { Text(stringResource(Res.string.settings_open_system)) }
    }

    Text(
      text = stringResource(Res.string.settings_edition),
      style = MaterialTheme.typography.h6,
      color = MaterialTheme.colors.onBackground,
      modifier = Modifier.padding(top = 24.dp).semantics { heading() },
    )
    Hint(stringResource(Res.string.settings_edition_hint))
    Column(modifier = Modifier.selectableGroup().padding(top = 8.dp)) {
      Edition.entries.forEach { edition ->
        EditionRow(stringResource(edition.label), edition == state.edition) { onSelectEdition(edition) }
      }
    }
  }
}

@Composable
private fun EditionRow(name: String, isSelected: Boolean, onSelect: () -> Unit) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .selectable(selected = isSelected, role = Role.RadioButton, onClick = onSelect),
  ) {
    RadioButton(selected = isSelected, onClick = null)
    Text(
      text = name,
      style = MaterialTheme.typography.body1,
      color = MaterialTheme.colors.onBackground,
      modifier = Modifier.padding(start = 16.dp),
    )
  }
}

@Composable
private fun Hint(text: String, modifier: Modifier = Modifier) {
  Text(
    text = text,
    style = MaterialTheme.typography.body2,
    color = MaterialTheme.colors.onBackground.copy(alpha = 0.8f),
    modifier = modifier,
  )
}

private val Edition.label: StringResource
  get() = when (this) {
    Edition.UK -> Res.string.edition_uk
    Edition.US -> Res.string.edition_us
    Edition.AU -> Res.string.edition_au
    Edition.EUROPE -> Res.string.edition_europe
    Edition.INTERNATIONAL -> Res.string.edition_international
  }
