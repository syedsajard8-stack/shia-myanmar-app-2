package org.shiamyanmar.companion.ui.prayer

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PrayerTimesUiState(
    val selectedCity: String = "Yangon, Myanmar",
    val calculationMethodLabel: String = "Jafari (Leva Institute, Qum) — Pending Engine",
    val locationPermissionGranted: Boolean = false
)

class PrayerTimesViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PrayerTimesUiState())
    val uiState: StateFlow<PrayerTimesUiState> = _uiState.asStateFlow()
}
