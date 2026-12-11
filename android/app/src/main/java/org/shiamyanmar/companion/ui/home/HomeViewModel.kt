package org.shiamyanmar.companion.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.shiamyanmar.companion.data.preferences.UserPreferencesRepository
import org.shiamyanmar.companion.data.repository.DemoFoundationRepository
import org.shiamyanmar.companion.domain.model.DemoDashboardSnapshot

data class HomeUiState(
    val preferredCity: String = "Yangon, Myanmar",
    val demoSnapshot: DemoDashboardSnapshot = DemoDashboardSnapshot(
        sampleGregorianDate = "",
        sampleHijriDate = "",
        sampleLocation = "",
        nextPrayerNameKey = "",
        nextPrayerSampleTime = "--:--",
        nextPrayerSampleCountdown = "--:--:--",
        prayers = emptyList()
    )
)

class HomeViewModel(
    preferencesRepository: UserPreferencesRepository,
    demoRepository: DemoFoundationRepository
) : ViewModel() {

    private val snapshot = demoRepository.getDemoDashboardSnapshot()

    val uiState: StateFlow<HomeUiState> = preferencesRepository.preferencesFlow
        .map { prefs ->
            HomeUiState(
                preferredCity = prefs.preferredCity,
                demoSnapshot = snapshot
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(demoSnapshot = snapshot)
        )

    companion object {
        fun provideFactory(
            preferencesRepository: UserPreferencesRepository,
            demoRepository: DemoFoundationRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(preferencesRepository, demoRepository) as T
            }
        }
    }
}
