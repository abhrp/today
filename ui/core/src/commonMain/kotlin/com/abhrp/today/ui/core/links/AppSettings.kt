package com.abhrp.today.ui.core.links

import androidx.compose.runtime.Composable

/** Opens this app's page in the system settings, the only place to allow what was refused before. */
@Composable
expect fun rememberAppSettingsOpener(): () -> Unit
