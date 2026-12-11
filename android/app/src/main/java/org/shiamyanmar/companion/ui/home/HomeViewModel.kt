package org.shiamyanmar.companion.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.shiamyanmar.companion.data.preferences.UserPreferencesRepository
import org.shiamyanmar.companion.data.repository.PrayerTimesRepository
import org.shiamyanmar.companion.domain.model.DailyPrayerSchedule
import org.shiamyanmar.companion.domain.model.UserPreferences

data class HomeUiState(
    val preferredCity: String = "Yangon, Myanmar",
    val prayerSchedule: DailyPrayerSchedule? = null
)

class HomeViewModel(
    preferencesRepository: UserPreferencesRepository,
    prayerTimesRepository: PrayerTimesRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        preferencesRepository.preferencesFlow,
        prayerTimesRepository.observeLiveSchedule()
    ) { prefs, schedule ->
        HomeUiState(
            preferredCity = schedule.location?.displayTitle ?: prefs.preferredCity,
            prayerSchedule = schedule
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            prayerSchedule = prayerTimesRepository.calculateScheduleForPreferences(UserPreferences())
        )
    )

    companion object {
        fun provideFactory(
            preferencesRepository: UserPreferencesRepository,
            prayerTimesRepository: PrayerTimesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(preferencesRepository, prayerTimesRepository) as T
            }
        }
    }
}
