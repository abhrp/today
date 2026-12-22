package com.abhrp.today.ui.search.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.paging.compose.collectAsLazyPagingItems
import com.abhrp.today.domain.model.SearchRequest
import com.abhrp.today.domain.model.StoryOrder
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.order_newest
import com.abhrp.today.ui.core.resources.order_oldest
import com.abhrp.today.ui.core.resources.order_relevance
import com.abhrp.today.ui.core.resources.search_clear
import com.abhrp.today.ui.core.resources.search_empty
import com.abhrp.today.ui.core.resources.search_hint
import com.abhrp.today.ui.core.resources.search_recent
import com.abhrp.today.ui.core.resources.search_recent_clear
import com.abhrp.today.ui.core.resources.search_too_short
import com.abhrp.today.ui.core.theme.AppIcons
import com.abhrp.today.ui.core.views.ChoiceChip
import com.abhrp.today.ui.search.presentation.SearchViewModel
import com.abhrp.today.ui.stories.PagedStories
import com.abhrp.today.ui.stories.SectionFilter
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SearchScreen(navHostController: NavHostController) = SearchScreen(navHostController, koinViewModel())

@Composable
internal fun SearchScreen(navHostController: NavHostController, viewModel: SearchViewModel) {
  val results by viewModel.results.collectAsState()
  val recentSearches by viewModel.recentSearches.collectAsState()
  val sections by viewModel.sections.collectAsState()
  var text by rememberSaveable { mutableStateOf(results?.request?.text.orEmpty()) }
  var tooShort by rememberSaveable { mutableStateOf(false) }
  val focusManager = LocalFocusManager.current
  val keyboard = LocalSoftwareKeyboardController.current
  val search = {
    tooShort = !viewModel.search(text)
    if (!tooShort) {
      focusManager.clearFocus()
      // Focus can go straight back to the only field, so clearing it does not always do this.
      keyboard?.hide()
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    SearchField(
      text = text,
      error = if (tooShort) stringResource(Res.string.search_too_short, SearchRequest.MIN_LENGTH) else null,
      onTextChange = {
        text = it
        tooShort = false
      },
      onSearch = search,
      onClear = {
        text = ""
        tooShort = false
        viewModel.reset()
      },
    )
    val current = results
    if (current == null) {
      RecentSearches(
        searches = recentSearches,
        onSelect = {
          text = it
          search()
        },
        onClear = viewModel::clearRecent,
      )
    } else {
      SectionFilter(sections, selectedId = current.request.sectionId, onSelect = viewModel::setSection)
      OrderChips(selected = current.request.order, onSelect = viewModel::setOrder)
      key(current) {
        PagedStories(current.stories.collectAsLazyPagingItems(), navHostController) {
          Message(stringResource(Res.string.search_empty, current.request.text))
        }
      }
    }
  }
}

@Composable
private fun SearchField(
  text: String,
  error: String?,
  onTextChange: (String) -> Unit,
  onSearch: () -> Unit,
  onClear: () -> Unit,
) {
  Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
    OutlinedTextField(
      value = text,
      onValueChange = onTextChange,
      placeholder = { Text(stringResource(Res.string.search_hint)) },
      leadingIcon = { Icon(AppIcons.Search, contentDescription = null) },
      trailingIcon = if (text.isEmpty()) {
        null
      } else {
        { IconButton(onClick = onClear) { Icon(AppIcons.Close, stringResource(Res.string.search_clear)) } }
      },
      singleLine = true,
      isError = error != null,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
      keyboardActions = KeyboardActions(onSearch = { onSearch() }),
      colors = TextFieldDefaults.outlinedTextFieldColors(textColor = MaterialTheme.colors.onBackground),
      modifier = Modifier.fillMaxWidth().testTag("search.field"),
    )
    if (error != null) {
      Text(text = error, style = MaterialTheme.typography.caption, color = MaterialTheme.colors.error)
    }
  }
}

@Composable
private fun OrderChips(selected: StoryOrder, onSelect: (StoryOrder) -> Unit) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp).selectableGroup(),
  ) {
    StoryOrder.entries.forEach { order ->
      val label = when (order) {
        StoryOrder.RELEVANCE -> Res.string.order_relevance
        StoryOrder.NEWEST -> Res.string.order_newest
        StoryOrder.OLDEST -> Res.string.order_oldest
      }
      ChoiceChip(label = stringResource(label), selected = order == selected, onSelect = { onSelect(order) })
    }
  }
}

@Composable
private fun RecentSearches(searches: List<String>, onSelect: (String) -> Unit, onClear: () -> Unit) {
  if (searches.isEmpty()) return
  LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp), modifier = Modifier.fillMaxSize()) {
    item(key = "title") {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = stringResource(Res.string.search_recent),
          style = MaterialTheme.typography.subtitle1,
          color = MaterialTheme.colors.onBackground,
          modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onClear) { Text(stringResource(Res.string.search_recent_clear)) }
      }
    }
    items(searches, key = { "search $it" }) { search ->
      Text(
        text = search,
        style = MaterialTheme.typography.body1,
        color = MaterialTheme.colors.onBackground,
        modifier = Modifier.fillMaxWidth().clickable { onSelect(search) }.padding(vertical = 12.dp),
      )
    }
  }
}

@Composable
private fun Message(text: String) {
  Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(32.dp)) {
    Text(
      text = text,
      style = MaterialTheme.typography.h6,
      color = MaterialTheme.colors.onBackground,
      textAlign = TextAlign.Center,
    )
  }
}
