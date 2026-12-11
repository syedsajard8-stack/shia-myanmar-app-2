package org.shiamyanmar.companion.ui.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.shiamyanmar.companion.data.preferences.UserPreferencesRepository

data class QuranUiState(
    val arabicFontSizeSp: Float = 24f,
    val datasetReady: Boolean = false
)

class QuranViewModel(
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<QuranUiState> = preferencesRepository.preferencesFlow
        .map { prefs ->
            QuranUiState(
                arabicFontSizeSp = prefs.arabicFontSizeSp,
                datasetReady = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = QuranUiState()
        )

    companion object {
        fun provideFactory(
            preferencesRepository: UserPreferencesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return QuranViewModel(preferencesRepository) as T
            }
        }
    }
}
