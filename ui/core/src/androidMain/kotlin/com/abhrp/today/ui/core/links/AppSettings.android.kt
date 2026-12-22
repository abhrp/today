package com.abhrp.today.ui.core.links

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.abhrp.today.common.logging.AppLogger

@Composable
actual fun rememberAppSettingsOpener(): () -> Unit {
  val context = LocalContext.current
  return remember(context) {
    {
      val page = Uri.fromParts("package", context.packageName, null)
      try {
        context.startActivity(
          Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, page).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
      } catch (e: ActivityNotFoundException) {
        AppLogger.e("No settings page for the app", e)
      }
    }
  }
}
