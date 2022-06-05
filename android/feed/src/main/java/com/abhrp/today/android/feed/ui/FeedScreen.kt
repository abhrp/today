package com.abhrp.today.android.feed.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.abhrp.today.android.core.resource.ViewState.Empty
import com.abhrp.today.android.core.resource.ViewState.Error
import com.abhrp.today.android.core.resource.ViewState.Loading
import com.abhrp.today.android.core.resource.ViewState.Success
import com.abhrp.today.android.feed.R
import com.abhrp.today.android.feed.presentation.FeedViewModel

@Composable
fun FeedScreen() {
  val viewModel = hiltViewModel<FeedViewModel>()

  when(viewModel.newsFeedFlow.collectAsState().value) {
    is Loading -> {
      Text(
        text = stringResource(R.string.loading),
        modifier = Modifier.padding(16.dp)
      )
    }
    is Empty -> {
      Text(
        text = stringResource(R.string.empty_message),
        modifier = Modifier.padding(16.dp)
      )
    }
    is Success -> {
      Text(
        text = stringResource(R.string.success_message),
        modifier = Modifier.padding(16.dp)
      )
    }
    is Error -> {
      Text(
        text = stringResource(R.string.failure_message),
        modifier = Modifier.padding(16.dp)
      )
    }
  }
}