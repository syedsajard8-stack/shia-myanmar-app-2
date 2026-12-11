package org.shiamyanmar.companion.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.shiamyanmar.companion.core.localization.AppLanguage
import org.shiamyanmar.companion.core.localization.LocaleManager
import org.shiamyanmar.companion.data.preferences.UserPreferencesRepository
import org.shiamyanmar.companion.data.repository.PrayerTimesRepository
import org.shiamyanmar.companion.domain.model.AppThemeMode
import org.shiamyanmar.companion.domain.model.UserPreferences

class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val prayerTimesRepository: PrayerTimesRepository? = null
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    fun selectLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
            LocaleManager.applyLanguage(language)
        }
    }

    fun selectTheme(themeMode: AppThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(themeMode)
        }
    }

    fun updateArabicFontSize(sizeSp: Float) {
        viewModelScope.launch {
            preferencesRepository.setArabicFontSize(sizeSp)
        }
    }

    fun adjustHijriDays(days: Int) {
        viewModelScope.launch {
            preferencesRepository.setHijriAdjustment(days)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
            prayerTimesRepository?.rescheduleNotificationsFromPreferences()
        }
    }

    companion object {
        fun provideFactory(
            preferencesRepository: UserPreferencesRepository,
            prayerTimesRepository: PrayerTimesRepository? = null
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(preferencesRepository, prayerTimesRepository) as T
            }
        }
    }
}
