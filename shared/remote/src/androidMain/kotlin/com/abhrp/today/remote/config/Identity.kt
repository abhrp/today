package com.abhrp.today.remote.config

import android.content.Context
import java.util.UUID

/**
 * A random per-install identifier sent with each request. It is not a secret, so it lives in
 * plain SharedPreferences: EncryptedSharedPreferences is deprecated and throws on first use
 * after a keystore reset or a restore, which used to crash the first network call.
 */
actual class Identity(context: Context) {

  private val sharedPreferences =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  init {
    // Remove the file left by the old encrypted store; its value cannot be read without it.
    context.deleteSharedPreferences(LEGACY_ENCRYPTED_PREFS_NAME)
  }

  @Synchronized
  actual fun getIdentifier(): String {
    sharedPreferences.getString(KEY_DEVICE_IDENTIFIER, null)?.let { return it }
    val identifier = UUID.randomUUID().toString()
    sharedPreferences.edit().putString(KEY_DEVICE_IDENTIFIER, identifier).apply()
    return identifier
  }

  private companion object {
    const val PREFS_NAME = "today_identity"
    const val LEGACY_ENCRYPTED_PREFS_NAME = "today_remote_encrypted"
    const val KEY_DEVICE_IDENTIFIER = "deviceIdentifier"
  }
}
