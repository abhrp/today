package com.abhrp.today.ui.saved.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipeLeft
import androidx.navigation.compose.rememberNavController
import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.SavedArticle
import com.abhrp.today.domain.repository.SavedArticleRepository
import com.abhrp.today.domain.usecase.ObserveSavedArticlesUseCase
import com.abhrp.today.domain.usecase.RemoveSavedArticleUseCase
import com.abhrp.today.domain.usecase.SaveArticleUseCase
import com.abhrp.today.ui.core.theme.NewsAppTheme
import com.abhrp.today.ui.saved.presentation.SavedViewModel
import kotlin.test.Test
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalTestApi::class)
class SavedScreenTest {
  private val saved = MutableStateFlow(
    listOf("first", "second").associateWith { Instant.parse("2026-12-20T10:00:00Z") }
  )
  private val repository = object : SavedArticleRepository {
    override suspend fun saveArticle(articleId: String, savedAt: Instant) { saved.value += articleId to savedAt }
    override suspend fun removeArticle(articleId: String) { saved.value -= articleId }
    override fun observeSavedArticles(): Flow<List<SavedArticle>> =
      saved.map { map -> map.map { (id, savedAt) -> SavedArticle(article(id), savedAt) } }
    override fun observeIsSaved(articleId: String): Flow<Boolean> = saved.map { articleId in it }
  }

  private fun ComposeUiTest.showSaved() {
    val viewModel = SavedViewModel(
      ObserveSavedArticlesUseCase(repository),
      SaveArticleUseCase(repository),
      RemoveSavedArticleUseCase(repository),
    )
    setContent { NewsAppTheme { SavedScreen(rememberNavController(), viewModel) } }
    waitForRows(2)
  }

  private fun ComposeUiTest.waitForRows(count: Int) = waitUntil(timeoutMillis = 5_000) {
    onAllNodesWithTag("saved.row").fetchSemanticsNodes().size == count
  }

  @Test
  fun removedArticleComesBackWithUndo() = runComposeUiTest {
    showSaved()

    onAllNodesWithTag("saved.remove").onFirst().performClick()
    waitForRows(1)
    onNodeWithText("Undo").performClick()

    waitForRows(2)
  }

  @Test
  fun swipingRemovesAndTheUndoneRowIsUsableAgain() = runComposeUiTest {
    showSaved()

    onAllNodesWithTag("saved.row").onFirst().performTouchInput { swipeLeft() }
    waitForRows(1)
    onNodeWithText("Undo").performClick()
    waitForRows(2)

    onAllNodesWithTag("saved.row").onFirst().performTouchInput { swipeLeft() }
    waitForRows(1)
  }

  @Test
  fun removingTheLastArticleShowsTheEmptyState() = runComposeUiTest {
    showSaved()

    onAllNodesWithTag("saved.remove").onFirst().performClick()
    waitForRows(1)
    onAllNodesWithTag("saved.remove").onFirst().performClick()

    waitForRows(0)
    onNodeWithText("Nothing saved yet").assertExists()
  }

  private fun article(id: String) = Article(
    id = id,
    type = "article",
    title = "Title $id",
    body = "",
    bodyText = "",
    publishedAt = Instant.parse("2026-12-20T10:00:00Z"),
    lastModified = Instant.parse("2026-12-20T10:00:00Z"),
    publication = "The Guardian",
    sectionName = "World",
    sectionId = "world",
  )
}
