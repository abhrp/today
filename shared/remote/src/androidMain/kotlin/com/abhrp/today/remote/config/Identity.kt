package com.abhrp.today.remote.config

import android.content.Context
import java.util.UUID

actual class Identity(context: Context) {

  private val sharedPreferences = context.getSharedPreferences("today_remote", Context.MODE_PRIVATE)

  actual fun getIdentifier(): String {
    val deviceIdentifier = sharedPreferences.getString("deviceIdentifier", null)
    if (deviceIdentifier == null) {
      val identifier = UUID.randomUUID().toString()
      sharedPreferences.edit().putString("deviceIdentifier", identifier).apply()
      return identifier
    }
    return deviceIdentifier
  }
}