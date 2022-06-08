package com.abhrp.today.android.core.components

import androidx.compose.ui.graphics.vector.ImageVector
import com.abhrp.today.android.core.components.appicons.Error
import com.abhrp.today.android.core.components.appicons.Noresult
import kotlin.collections.List as ____KtList

public object AppIcons

private var __AppIcons: ____KtList<ImageVector>? = null

public val AppIcons.AppIcons: ____KtList<ImageVector>
  get() {
    if (__AppIcons != null) {
      return __AppIcons!!
    }
    __AppIcons = listOf(Noresult, Error)
    return __AppIcons!!
  }
