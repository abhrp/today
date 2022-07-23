package com.abhrp.today.android

import android.app.Application
import com.facebook.flipper.android.AndroidFlipperClient
import com.facebook.flipper.android.utils.FlipperUtils
import com.facebook.flipper.plugins.crashreporter.CrashReporterPlugin
import com.facebook.flipper.plugins.inspector.DescriptorMapping
import com.facebook.flipper.plugins.inspector.InspectorFlipperPlugin
import com.facebook.flipper.plugins.network.NetworkFlipperPlugin
import com.facebook.soloader.SoLoader

fun Application.installDebugTools() {
  val application = this
  SoLoader.init(application, false)

  if (BuildConfig.DEBUG && FlipperUtils.shouldEnableFlipper(application)) {
    AndroidFlipperClient.getInstance(application).apply {
      addPlugin(InspectorFlipperPlugin(application, DescriptorMapping.withDefaults()))
      addPlugin(CrashReporterPlugin.getInstance())
      addPlugin(NetworkFlipperPlugin())
      start()
    }
  }
}