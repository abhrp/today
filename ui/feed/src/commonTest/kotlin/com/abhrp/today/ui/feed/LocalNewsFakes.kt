package com.abhrp.today.ui.feed

import com.abhrp.today.domain.location.PlaceFinder
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.KnownPlace
import com.abhrp.today.domain.model.LocalNews
import com.abhrp.today.domain.model.LocalNewsChoice
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.model.Place
import com.abhrp.today.domain.model.PlaceMatch
import com.abhrp.today.domain.repository.LocalNewsRepository
import com.abhrp.today.domain.repository.SettingsRepository
import com.abhrp.today.domain.result.Outcome
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeSettings : SettingsRepository {
  val choice = MutableStateFlow(LocalNewsChoice.UNDECIDED)
  val edition = MutableStateFlow(Edition.UK)
  private var place: KnownPlace? = null

  override fun observeEdition() = edition
  override suspend fun setEdition(edition: Edition) {
    this.edition.value = edition
  }

  override fun observeLocalNewsChoice() = choice
  override suspend fun setLocalNewsChoice(choice: LocalNewsChoice) {
    this.choice.value = choice
  }
  override suspend fun getLastPlace() = place
  override suspend fun setLastPlace(place: KnownPlace?) {
    this.place = place
  }
}

internal class FakePlaceFinder : PlaceFinder {
  var lookups = 0
  var place: Place? = Place("Berlin", "DE")
  override val isAllowed = true
  override suspend fun findPlace(): Place? {
    lookups++
    return place
  }
}

internal class FakeLocalNews : LocalNewsRepository {
  var answer: Outcome<LocalNews> = Outcome.Success(
    LocalNews(
      placeName = "Germany",
      match = PlaceMatch.COUNTRY,
      page = FeedPage(
        pageNo = 1,
        items = listOf(NewsItem("1", "local", "article", "Local story", "", Clock.System.now(), "", "World")),
        totalPages = 1,
      ),
    ),
  )

  override suspend fun getLocalNews(place: Place, pageNo: Int, pageSize: Int) = answer
}
