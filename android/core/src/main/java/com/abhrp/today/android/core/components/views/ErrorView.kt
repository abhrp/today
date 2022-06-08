package com.abhrp.today.android.core.components.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhrp.today.android.core.components.AppIcons
import com.abhrp.today.android.core.components.appicons.Error

@Composable
fun ErrorView(error: String, modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .fillMaxHeight()
      .background(MaterialTheme.colors.error),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = AppIcons.Error,
        contentDescription = null,
        tint = MaterialTheme.colors.onError,
        modifier = Modifier
          .requiredHeight(200.dp)
          .requiredWidth(200.dp)
      )
      Text(
        text = error,
        color = MaterialTheme.colors.onError,
        modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
        fontSize = 24.sp,
        textAlign = TextAlign.Center,
      )
    }
  }
}