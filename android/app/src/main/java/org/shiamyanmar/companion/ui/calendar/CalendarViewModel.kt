package org.shiamyanmar.companion.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.shiamyanmar.companion.data.preferences.UserPreferencesRepository

enum class CalendarViewMode { GREGORIAN, HIJRI }

data class CalendarUiState(
    val viewMode: CalendarViewMode = CalendarViewMode.HIJRI,
    val hijriAdjustmentDays: Int = 0
)

class CalendarViewModel(
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val viewModeFlow = MutableStateFlow(CalendarViewMode.HIJRI)

    val uiState: StateFlow<CalendarUiState> = combine(
        viewModeFlow,
        preferencesRepository.preferencesFlow
    ) { mode, prefs ->
        CalendarUiState(
            viewMode = mode,
            hijriAdjustmentDays = prefs.hijriAdjustmentDays
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState()
    )

    fun setViewMode(mode: CalendarViewMode) {
        viewModeFlow.value = mode
    }

    companion object {
        fun provideFactory(
            preferencesRepository: UserPreferencesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CalendarViewModel(preferencesRepository) as T
            }
        }
    }
}
