package com.abhrp.today.ui.article.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performFirstLinkClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.runComposeUiTest
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.ui.article.entities.ArticleView
import com.abhrp.today.ui.article.html.parseArticleHtml
import com.abhrp.today.ui.core.navigation.ArticleRoute
import com.abhrp.today.ui.core.navigation.BrowserRoute
import com.abhrp.today.ui.core.navigation.HomeRoute
import com.abhrp.today.ui.core.theme.NewsAppTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock

@OptIn(ExperimentalTestApi::class)
class ArticleLayoutTest {
  private lateinit var navController: NavHostController
  private var isSaved by mutableStateOf(false)

  private var endReached = 0
  private var related by mutableStateOf(emptyList<NewsItem>())

  private fun ComposeUiTest.showArticle(body: String) = setContent {
    navController = rememberNavController()
    NewsAppTheme {
      NavHost(navController, startDestination = HomeRoute) {
        composable<HomeRoute> {
          ArticleLayout(
            navController,
            article(body),
            isSaved = isSaved,
            onToggleSaved = { isSaved = !isSaved },
            related = related,
            onEndReached = { endReached++ },
          )
        }
        composable<ArticleRoute> {}
        composable<BrowserRoute> {}
      }
    }
  }

  private fun ComposeUiTest.clickLinkIn(text: String) {
    // The body is a lazy list below the header image.
    onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text))
    onNodeWithText(text).performFirstLinkClick()
    waitForIdle()
  }

  @Test
  fun guardianStoryLinkOpensAsAnArticle() = runComposeUiTest {
    showArticle("""<p>See <a href="https://www.theguardian.com/world/2026/dec/21/story">this story</a></p>""")

    clickLinkIn("See this story")

    assertEquals(
      ArticleRoute(articleId = "world/2026/dec/21/story"),
      navController.currentBackStackEntry?.toRoute<ArticleRoute>(),
    )
  }

  @Test
  fun profileLinkOpensInTheBrowserScreen() = runComposeUiTest {
    val url = "https://www.theguardian.com/profile/jamiegrierson"
    showArticle("""<p>By <a href="$url">Jamie</a></p>""")

    clickLinkIn("By Jamie")

    assertEquals(BrowserRoute(url), navController.currentBackStackEntry?.toRoute<BrowserRoute>())
  }

  @Test
  fun saveButtonNamesWhatATapWillDo() = runComposeUiTest {
    showArticle("<p>body</p>")
    onNodeWithTag("article.saveToggle").assertContentDescriptionEquals("Save article").performClick()
    onNodeWithTag("article.saveToggle").assertContentDescriptionEquals("Remove from Saved")
  }

  @Test
  fun relatedStoriesAreAskedForAtTheEndAndOpenAsArticles() = runComposeUiTest {
    showArticle((1..60).joinToString("") { "<p>Paragraph $it</p>" })
    waitForIdle()
    assertEquals(0, endReached)

    onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Paragraph 60"))
    waitUntil { endReached == 1 }
    related = listOf(NewsItem("1", "world/related", "article", "Read next", "", Clock.System.now(), "", "World"))
    waitForIdle()
    onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Read next"))
    onNodeWithText("Read next").performClick()
    waitForIdle()

    assertEquals(
      ArticleRoute(articleId = "world/related"),
      navController.currentBackStackEntry?.toRoute<ArticleRoute>(),
    )
  }

  private fun article(body: String) = ArticleView(
    headerImageUrl = "",
    headline = "Headline",
    subtitle = "",
    byline = "Reporter",
    publishedDateTime = "21 Dec 2026 1:09 PM",
    lastModifiedDateTime = Clock.System.now(),
    body = parseArticleHtml(body),
    sectionName = "World",
  )
}
