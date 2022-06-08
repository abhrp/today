package com.abhrp.today.android.core.components.appicons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType.Companion.NonZero
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Butt
import androidx.compose.ui.graphics.StrokeJoin.Companion.Miter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.abhrp.today.android.core.components.AppIcons

public val AppIcons.Error: ImageVector
  get() {
    if (_error != null) {
      return _error!!
    }
    _error = Builder(
      name = "Error", defaultWidth = 512.0.dp, defaultHeight = 512.0.dp,
      viewportWidth = 512.0f, viewportHeight = 512.0f
    ).apply {
      path(
        fill = SolidColor(Color(0xFF000000)), stroke = SolidColor(Color(0x00000000)),
        strokeLineWidth = 0.0f, strokeLineCap = Butt, strokeLineJoin = Miter,
        strokeLineMiter = 4.0f, pathFillType = NonZero
      ) {
        moveTo(149.5f, 2.0f)
        curveToRelative(-5.8f, 2.8f, -145.9f, 143.2f, -148.0f, 148.2f)
        curveToRelative(-1.3f, 3.3f, -1.5f, 16.2f, -1.5f, 106.0f)
        curveToRelative(0.0f, 99.7f, 0.0f, 102.3f, 2.0f, 106.2f)
        curveToRelative(2.8f, 5.8f, 143.1f, 145.9f, 148.2f, 148.1f)
        curveToRelative(3.3f, 1.3f, 16.2f, 1.5f, 106.0f, 1.5f)
        curveToRelative(99.7f, -0.0f, 102.3f, -0.0f, 106.2f, -2.0f)
        curveToRelative(5.8f, -2.8f, 145.9f, -143.1f, 148.1f, -148.2f)
        curveToRelative(1.3f, -3.3f, 1.5f, -16.2f, 1.5f, -105.8f)
        curveToRelative(0.0f, -89.6f, -0.2f, -102.5f, -1.5f, -105.8f)
        curveToRelative(-2.2f, -5.1f, -142.3f, -145.4f, -148.1f, -148.2f)
        curveToRelative(-3.9f, -2.0f, -6.5f, -2.0f, -106.5f, -2.0f)
        curveToRelative(-100.1f, -0.0f, -102.5f, -0.0f, -106.4f, 2.0f)
        close()
        moveTo(298.0f, 92.8f)
        curveToRelative(2.1f, 1.1f, 4.4f, 3.6f, 5.9f, 6.3f)
        lineToRelative(2.4f, 4.4f)
        lineToRelative(-7.8f, 92.5f)
        curveToRelative(-8.5f, 102.5f, -7.9f, 98.6f, -15.4f, 102.8f)
        curveToRelative(-3.7f, 2.1f, -5.1f, 2.2f, -27.0f, 2.2f)
        curveToRelative(-21.4f, -0.0f, -23.5f, -0.2f, -27.2f, -2.1f)
        curveToRelative(-7.4f, -3.7f, -6.9f, -0.3f, -15.4f, -102.3f)
        curveToRelative(-4.2f, -50.5f, -7.4f, -93.0f, -7.0f, -94.4f)
        curveToRelative(1.0f, -3.9f, 4.1f, -7.7f, 7.7f, -9.5f)
        curveToRelative(2.9f, -1.4f, 8.4f, -1.7f, 41.8f, -1.7f)
        curveToRelative(35.5f, -0.0f, 38.8f, 0.1f, 42.0f, 1.8f)
        close()
        moveTo(265.2f, 332.1f)
        curveToRelative(18.0f, 3.9f, 31.8f, 18.4f, 35.0f, 36.8f)
        curveToRelative(4.1f, 23.9f, -12.7f, 47.1f, -37.1f, 51.3f)
        curveToRelative(-29.6f, 5.1f, -56.4f, -21.7f, -51.3f, -51.3f)
        curveToRelative(4.4f, -25.4f, 28.6f, -42.1f, 53.4f, -36.8f)
        close()
      }
      path(
        fill = SolidColor(Color(0xFF000000)), stroke = SolidColor(Color(0x00000000)),
        strokeLineWidth = 0.0f, strokeLineCap = Butt, strokeLineJoin = Miter,
        strokeLineMiter = 4.0f, pathFillType = NonZero
      ) {
        moveTo(237.6f, 124.2f)
        curveToRelative(0.2f, 1.8f, 2.9f, 33.7f, 5.9f, 70.8f)
        curveToRelative(3.0f, 37.1f, 5.7f, 69.4f, 6.1f, 71.7f)
        lineToRelative(0.5f, 4.3f)
        lineToRelative(5.9f, -0.0f)
        lineToRelative(5.9f, -0.0f)
        lineToRelative(0.5f, -4.3f)
        curveToRelative(0.4f, -2.3f, 3.1f, -34.6f, 6.1f, -71.7f)
        curveToRelative(3.0f, -37.1f, 5.7f, -69.0f, 5.9f, -70.8f)
        lineToRelative(0.5f, -3.2f)
        lineToRelative(-18.9f, -0.0f)
        lineToRelative(-18.9f, -0.0f)
        lineToRelative(0.5f, 3.2f)
        close()
      }
      path(
        fill = SolidColor(Color(0xFF000000)), stroke = SolidColor(Color(0x00000000)),
        strokeLineWidth = 0.0f, strokeLineCap = Butt, strokeLineJoin = Miter,
        strokeLineMiter = 4.0f, pathFillType = NonZero
      ) {
        moveTo(248.9f, 363.2f)
        curveToRelative(-4.3f, 2.4f, -7.9f, 8.3f, -7.9f, 12.8f)
        curveToRelative(0.0f, 7.2f, 7.7f, 15.0f, 14.9f, 15.0f)
        curveToRelative(4.9f, -0.0f, 10.3f, -3.3f, 12.9f, -7.8f)
        curveToRelative(2.8f, -5.0f, 2.8f, -8.4f, 0.1f, -13.9f)
        curveToRelative(-3.7f, -7.7f, -12.7f, -10.4f, -20.0f, -6.1f)
        close()
      }
    }
      .build()
    return _error!!
  }

private var _error: ImageVector? = null
