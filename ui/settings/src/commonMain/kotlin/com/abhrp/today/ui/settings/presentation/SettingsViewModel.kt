package com.abhrp.today.ui.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.location.PlaceFinder
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.LocalNewsChoice
import com.abhrp.today.domain.usecase.ObserveEditionUseCase
import com.abhrp.today.domain.usecase.ObserveLocalNewsChoiceUseCase
import com.abhrp.today.domain.usecase.SetEditionUseCase
import com.abhrp.today.domain.usecase.SetLocalNewsChoiceUseCase
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class SettingsState(
  val edition: Edition,
  val isLocalNewsOn: Boolean,
  /** The reader wants local news, but the system does not let the app use the location. */
  val needsLocation: Boolean,
)

internal class SettingsViewModel(
  observeEdition: ObserveEditionUseCase,
  private val setEdition: SetEditionUseCase,
  observeLocalNewsChoice: ObserveLocalNewsChoiceUseCase,
  private val setLocalNewsChoice: SetLocalNewsChoiceUseCase,
  private val placeFinder: PlaceFinder,
) : ViewModel() {
  private val isLocationAllowed = MutableStateFlow(placeFinder.isAllowed)

  /** The reader has just refused the location, so the switch went back to off. */
  private val wasRefused = MutableStateFlow(false)

  /** Null until the settings have been read. */
  val state: StateFlow<SettingsState?> = combine(
    observeEdition(), observeLocalNewsChoice(), isLocationAllowed, wasRefused,
  ) { edition, choice, isAllowed, wasRefused ->
    val isOn = choice == LocalNewsChoice.ON
    SettingsState(edition, isLocalNewsOn = isOn, needsLocation = !isAllowed && (isOn || wasRefused))
  }
    .catch { e -> AppLogger.e("Failed to read the settings", e) }
    .stateIn(viewModelScope, SharingStarted.Eagerly, null)

  /** Call when the screen comes to the front: the permission can change in the system settings. */
  fun checkLocationPermission() {
    isLocationAllowed.value = placeFinder.isAllowed
  }

  fun selectEdition(edition: Edition) = store { setEdition(edition) }

  /** The answer to the location prompt, which follows the reader turning local news on. */
  fun onLocationAnswer(isAllowed: Boolean) {
    isLocationAllowed.value = isAllowed
    wasRefused.value = !isAllowed
    if (isAllowed) store { setLocalNewsChoice(LocalNewsChoice.ON) }
  }

  fun turnLocalNewsOff() {
    wasRefused.value = false
    store { setLocalNewsChoice(LocalNewsChoice.OFF) }
  }

  private fun store(write: suspend () -> Unit) {
    viewModelScope.launch {
      try {
        write()
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        // The screen goes on showing the stored value.
        AppLogger.e("Failed to store a setting", e)
      }
    }
  }
}
