package com.abhrp.today.android.core.links

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.abhrp.today.common.logging.AppLogger

/**
 * Opens a link outside the app: web pages in a Custom Tab (which falls back to the default
 * browser), other schemes such as mailto: in whichever app handles them.
 */
fun Context.openExternally(url: String) {
  val uri = Uri.parse(url)
  try {
    when (uri.scheme?.lowercase()) {
      "http", "https" -> CustomTabsIntent.Builder().build().launchUrl(this, uri)
      else -> startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
  } catch (e: ActivityNotFoundException) {
    AppLogger.e("No app can open link with scheme ${uri.scheme}")
  }
}
