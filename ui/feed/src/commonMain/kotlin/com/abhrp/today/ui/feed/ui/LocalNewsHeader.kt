package com.abhrp.today.ui.feed.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.abhrp.today.domain.model.LocalNews
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.model.PlaceMatch
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.local_accept
import com.abhrp.today.ui.core.resources.local_decline
import com.abhrp.today.ui.core.resources.local_loading
import com.abhrp.today.ui.core.resources.local_mentions
import com.abhrp.today.ui.core.resources.local_news_for
import com.abhrp.today.ui.core.resources.local_offer
import com.abhrp.today.ui.core.resources.local_offer_title
import com.abhrp.today.ui.core.resources.local_unavailable
import com.abhrp.today.ui.core.resources.see_all
import com.abhrp.today.ui.feed.presentation.LocalNewsState
import com.abhrp.today.ui.stories.StoryCarousel
import org.jetbrains.compose.resources.stringResource

/** The local news part of Home, in whichever state it is. */
@Composable
internal fun LocalNewsHeader(
  state: LocalNewsState,
  onAccept: () -> Unit,
  onDecline: () -> Unit,
  onOpen: (NewsItem) -> Unit,
  onSeeAll: () -> Unit,
) {
  when (state) {
    LocalNewsState.Hidden -> Unit
    LocalNewsState.Offered -> LocalNewsOffer(onAccept, onDecline)
    LocalNewsState.Loading -> Note(stringResource(Res.string.local_loading))
    LocalNewsState.Unavailable -> Note(stringResource(Res.string.local_unavailable))
    is LocalNewsState.Shown -> StoryCarousel(
      title = localNewsTitle(state.news),
      stories = state.news.page.items,
      onOpen = onOpen,
      actionLabel = stringResource(Res.string.see_all),
      onAction = onSeeAll,
    )
  }
}

@Composable
internal fun localNewsTitle(news: LocalNews): String = when (news.match) {
  PlaceMatch.CITY, PlaceMatch.COUNTRY -> stringResource(Res.string.local_news_for, news.placeName)
  PlaceMatch.MENTION -> stringResource(Res.string.local_mentions, news.placeName)
}

@Composable
private fun LocalNewsOffer(onAccept: () -> Unit, onDecline: () -> Unit) {
  Card(elevation = 2.dp, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).testTag("local.offer")) {
    Column(modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp)) {
      Text(stringResource(Res.string.local_offer_title), style = MaterialTheme.typography.subtitle1)
      Text(
        text = stringResource(Res.string.local_offer),
        style = MaterialTheme.typography.body2,
        modifier = Modifier.padding(top = 4.dp),
      )
      Row {
        TextButton(onClick = onAccept) { Text(stringResource(Res.string.local_accept)) }
        TextButton(onClick = onDecline) { Text(stringResource(Res.string.local_decline)) }
      }
    }
  }
}

@Composable
private fun Note(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.body2,
    color = MaterialTheme.colors.onBackground.copy(alpha = 0.8f),
    modifier = Modifier.padding(vertical = 12.dp),
  )
}
