package com.abhrp.today.ui.article.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.abhrp.today.common.links.LinkPolicy
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.ui.article.entities.ArticleView
import com.abhrp.today.ui.core.links.rememberExternalLinkOpener
import com.abhrp.today.ui.core.navigation.navigateToArticle
import com.abhrp.today.ui.core.navigation.navigateToBrowser
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.last_updated
import com.abhrp.today.ui.core.resources.related_stories
import com.abhrp.today.ui.core.resources.remove_saved_article
import com.abhrp.today.ui.core.resources.save_article
import com.abhrp.today.ui.core.theme.AppIcons
import com.abhrp.today.ui.core.utils.elapsedTime
import com.abhrp.today.ui.core.views.DateView
import com.abhrp.today.ui.core.views.Divider
import com.abhrp.today.ui.core.views.NewsThumbnailWithTag
import com.abhrp.today.ui.stories.CompactStoryRow
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ArticleLayout(
  navHostController: NavHostController,
  data: ArticleView,
  isSaved: Boolean,
  onToggleSaved: () -> Unit,
  modifier: Modifier = Modifier,
  related: List<NewsItem> = emptyList(),
  onEndReached: () -> Unit = {},
) {
  val openExternally = rememberExternalLinkOpener()
  val onLink = remember(navHostController, openExternally) {
    { link: String -> navHostController.openLink(link, openExternally) }
  }
  LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 8.dp)) {
    item(key = "header") { ArticleHeader(data, isSaved, onToggleSaved) }
    articleBody(data.body, onLink)
    // Composed only once the reader has scrolled this far.
    item(key = "end") {
      LaunchedEffect(Unit) { onEndReached() }
      RelatedStories(related, onOpen = { navHostController.navigateToArticle(articleId = it.articleId) })
    }
  }
}

@Composable
private fun RelatedStories(stories: List<NewsItem>, onOpen: (NewsItem) -> Unit) {
  if (stories.isEmpty()) return
  Column(modifier = Modifier.padding(top = 16.dp)) {
    Text(
      text = stringResource(Res.string.related_stories),
      style = MaterialTheme.typography.h6,
      color = MaterialTheme.colors.onBackground,
      modifier = Modifier.padding(horizontal = 6.dp).semantics { heading() },
    )
    stories.forEach { story -> CompactStoryRow(story, onOpen = { onOpen(story) }) }
  }
}

@Composable
private fun ArticleHeader(data: ArticleView, isSaved: Boolean, onToggleSaved: () -> Unit) {
  Column {
    Row(verticalAlignment = Alignment.CenterVertically) {
      DateView(
        date = data.publishedDateTime,
        color = MaterialTheme.colors.onSurface,
        style = MaterialTheme.typography.subtitle2,
        textAlign = TextAlign.Start,
        modifier = Modifier
          .weight(1f)
          .padding(all = 6.dp)
      )
      SaveToggle(isSaved = isSaved, onToggle = onToggleSaved)
    }
    ArticleTitle(title = data.headline)
    ArticleImage(viewItem = data)
    ArticleByLine(byline = data.byline)
    DateView(
      date = stringResource(Res.string.last_updated, elapsedTime(instant = data.lastModifiedDateTime)),
      color = MaterialTheme.colors.onSurface,
      textAlign = TextAlign.End,
      style = MaterialTheme.typography.subtitle2,
      modifier = Modifier.padding(all = 6.dp)
    )
    Divider(
      thickness = 2.dp,
      color = MaterialTheme.colors.secondary.copy(0.5f),
      modifier = Modifier
        .padding(vertical = 4.dp, horizontal = 6.dp)
        .fillMaxWidth(0.5f)
        .align(Alignment.CenterHorizontally),
    )
  }
}

@Composable
private fun ArticleImage(viewItem: ArticleView, modifier: Modifier = Modifier) {
  NewsThumbnailWithTag(
    imageUrl = viewItem.headerImageUrl,
    aspectRatio = 5f / 3f,
    imageShape = RoundedCornerShape(0.dp),
    showTag = true,
    tagValue = viewItem.sectionName,
    tagShape = RoundedCornerShape(
      topStart = 0.dp,
      topEnd = 0.dp,
      bottomStart = 8.dp,
      bottomEnd = 0.dp
    ),
    tagAlignment = Alignment.TopEnd,
    modifier = modifier,
  )
}

@Composable
private fun ArticleTitle(title: String, modifier: Modifier = Modifier) {
  Row {
    Text(
      text = title,
      style = MaterialTheme.typography.h5,
      textAlign = TextAlign.Start,
      color = MaterialTheme.colors.onBackground,
      modifier = modifier.padding(all = 6.dp)
    )
  }
}

@Composable
private fun ArticleByLine(byline: String, modifier: Modifier = Modifier) {
  Row {
    Text(
      text = byline,
      style = MaterialTheme.typography.subtitle2,
      textAlign = TextAlign.Start,
      color = MaterialTheme.colors.onBackground,
      modifier = modifier.padding(all = 6.dp)
    )
  }
}

private fun NavHostController.openLink(link: String, openExternally: (String) -> Unit) {
  when (val destination = LinkPolicy.destinationFor(link)) {
    is LinkPolicy.Destination.Article -> navigateToArticle(articleId = destination.articleId)
    is LinkPolicy.Destination.InAppBrowser -> navigateToBrowser(destination.url)
    is LinkPolicy.Destination.External -> openExternally(destination.url)
  }
}

@Composable
private fun SaveToggle(isSaved: Boolean, onToggle: () -> Unit) {
  IconButton(onClick = onToggle, modifier = Modifier.testTag("article.saveToggle")) {
    Icon(
      imageVector = if (isSaved) AppIcons.Bookmark else AppIcons.BookmarkBorder,
      // Names the action, so screen readers say what a tap will do; that is why this is a plain
      // button and not a toggle, which would also announce "checked".
      contentDescription = stringResource(
        if (isSaved) Res.string.remove_saved_article else Res.string.save_article,
      ),
      tint = if (isSaved) MaterialTheme.colors.primary else MaterialTheme.colors.onBackground,
    )
  }
}
