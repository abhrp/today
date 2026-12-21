package com.abhrp.today.remote.config

import platform.Foundation.NSUUID
import platform.Foundation.NSUserDefaults

/** A random per-install identifier sent with each request, kept in NSUserDefaults. */
actual class Identity {
  private val defaults = NSUserDefaults.standardUserDefaults

  actual fun getIdentifier(): String {
    defaults.stringForKey(KEY_DEVICE_IDENTIFIER)?.let { return it }
    val identifier = NSUUID().UUIDString
    defaults.setObject(identifier, forKey = KEY_DEVICE_IDENTIFIER)
    return identifier
  }

  private companion object {
    const val KEY_DEVICE_IDENTIFIER = "deviceIdentifier"
  }
}
