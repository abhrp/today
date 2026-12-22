package com.abhrp.today.ui.settings

import com.abhrp.today.domain.location.PlaceFinder
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.KnownPlace
import com.abhrp.today.domain.model.LocalNewsChoice
import com.abhrp.today.domain.repository.SettingsRepository
import com.abhrp.today.domain.usecase.ObserveEditionUseCase
import com.abhrp.today.domain.usecase.ObserveLocalNewsChoiceUseCase
import com.abhrp.today.domain.usecase.SetEditionUseCase
import com.abhrp.today.domain.usecase.SetLocalNewsChoiceUseCase
import com.abhrp.today.ui.settings.presentation.SettingsState
import com.abhrp.today.ui.settings.presentation.SettingsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
  private val settings = object : SettingsRepository {
    val edition = MutableStateFlow(Edition.UK)
    val choice = MutableStateFlow(LocalNewsChoice.UNDECIDED)
    override fun observeEdition() = edition
    override suspend fun setEdition(edition: Edition) {
      this.edition.value = edition
    }
    override fun observeLocalNewsChoice() = choice
    override suspend fun setLocalNewsChoice(choice: LocalNewsChoice) {
      this.choice.value = choice
    }
    override suspend fun getLastPlace() = null
    override suspend fun setLastPlace(place: KnownPlace?) = Unit
  }

  private val finder = object : PlaceFinder {
    override var isAllowed = false
    override suspend fun findPlace() = null
  }

  private fun viewModel() = SettingsViewModel(
    ObserveEditionUseCase(settings),
    SetEditionUseCase(settings),
    ObserveLocalNewsChoiceUseCase(settings),
    SetLocalNewsChoiceUseCase(settings),
    finder,
  )

  @BeforeTest
  fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

  @AfterTest
  fun tearDown() = Dispatchers.resetMain()

  @Test
  fun chosenEditionIsStored() {
    val viewModel = viewModel()

    viewModel.selectEdition(Edition.AU)

    assertEquals(Edition.AU, settings.edition.value)
    assertEquals(SettingsState(Edition.AU, isLocalNewsOn = false, needsLocation = false), viewModel.state.value)
  }

  @Test
  fun refusingLocationKeepsLocalNewsOffAndPointsToTheSystemSettings() {
    val viewModel = viewModel()

    viewModel.onLocationAnswer(isAllowed = false)

    assertEquals(SettingsState(Edition.UK, isLocalNewsOn = false, needsLocation = true), viewModel.state.value)
  }

  @Test
  fun permissionTakenBackIsNoticedWhenTheScreenReturns() {
    finder.isAllowed = true
    val viewModel = viewModel()
    viewModel.onLocationAnswer(isAllowed = true)
    assertEquals(SettingsState(Edition.UK, isLocalNewsOn = true, needsLocation = false), viewModel.state.value)

    finder.isAllowed = false
    viewModel.checkLocationPermission()

    assertEquals(SettingsState(Edition.UK, isLocalNewsOn = true, needsLocation = true), viewModel.state.value)
  }

  @Test
  fun turningLocalNewsOffIsStored() {
    settings.choice.value = LocalNewsChoice.ON
    val viewModel = viewModel()

    viewModel.turnLocalNewsOff()

    assertEquals(LocalNewsChoice.OFF, settings.choice.value)
  }
}
