package com.abhrp.today.ui.core.links

import androidx.compose.runtime.Composable
import platform.UIKit.UIApplicationOpenSettingsURLString

@Composable
actual fun rememberAppSettingsOpener(): () -> Unit = { openExternally(UIApplicationOpenSettingsURLString) }
