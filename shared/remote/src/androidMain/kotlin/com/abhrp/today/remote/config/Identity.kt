package com.abhrp.today.remote.config

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.util.*

actual class Identity(context: Context) {

  private val masterKey = MasterKey.Builder(context)
    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
    .build()

  private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
    context,
    "today_remote_encrypted",
    masterKey,
    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
  )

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
