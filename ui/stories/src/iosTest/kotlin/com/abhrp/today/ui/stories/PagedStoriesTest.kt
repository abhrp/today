package com.abhrp.today.ui.stories

import androidx.compose.runtime.remember
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.navigation.compose.rememberNavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.ui.core.theme.NewsAppTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock

@OptIn(ExperimentalTestApi::class)
class PagedStoriesTest {
  private val pages = mutableMapOf<Int, Outcome<FeedPage>>()

  private fun ComposeUiTest.showFeed() = setContent {
    val feed = remember {
      pagedStories { pageNo -> pages[pageNo] ?: Outcome.Success(FeedPage(pageNo, emptyList())) }
    }
    NewsAppTheme { PagedStories(feed.collectAsLazyPagingItems(), rememberNavController()) }
  }

  private fun ComposeUiTest.waitForText(text: String) = waitUntil(timeoutMillis = 5_000) {
    runCatching { onNodeWithText(text, substring = true).assertExists() }.isSuccess
  }

  @Test
  fun failedFirstPageShowsTheErrorAndRetryLoadsIt() = runComposeUiTest {
    pages[1] = Outcome.Failure(DomainError.Network)
    showFeed()
    waitForText("You seem to be offline")

    pages[1] = Outcome.Success(FeedPage(1, listOf(item(1))))
    onNodeWithText("Retry").performClick()

    waitForText("Story 1")
  }

  @Test
  fun failedNextPageKeepsTheStoriesAndRetryContinues() = runComposeUiTest {
    pages[1] = Outcome.Success(FeedPage(1, listOf(item(1))))
    pages[2] = Outcome.Failure(DomainError.Http(503))
    showFeed()
    waitForText("load more stories")
    onNodeWithText("Story 1").assertIsDisplayed()

    pages[2] = Outcome.Success(FeedPage(2, listOf(item(2))))
    onNodeWithText("Retry").performClick()

    waitForText("Story 2")
    assertEquals(2, onAllNodesWithTag("feed.row").fetchSemanticsNodes().size)
  }

  private fun item(n: Int) = NewsItem(
    itemId = "item-$n",
    articleId = "world/story-$n",
    type = "article",
    title = "Story $n",
    url = "https://example.com/$n",
    publishedAt = Clock.System.now(),
    imageUrl = "",
    sectionName = "World",
  )
}
