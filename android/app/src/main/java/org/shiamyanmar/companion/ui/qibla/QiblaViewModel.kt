package org.shiamyanmar.companion.ui.qibla

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QiblaUiState(
    val hasCompassSensor: Boolean? = null,
    val hasLocationPermission: Boolean = false,
    val qiblaBearingDegrees: Float? = null
)

class QiblaViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(QiblaUiState())
    val uiState: StateFlow<QiblaUiState> = _uiState.asStateFlow()
}
