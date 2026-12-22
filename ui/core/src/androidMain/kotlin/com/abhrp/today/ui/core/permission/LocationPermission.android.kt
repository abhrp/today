package com.abhrp.today.ui.core.permission

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberLocationPermissionRequest(onAnswer: (isAllowed: Boolean) -> Unit): () -> Unit {
  // Answers yes at once when the permission is already there.
  val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), onAnswer)
  return remember(launcher) { { launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) } }
}
