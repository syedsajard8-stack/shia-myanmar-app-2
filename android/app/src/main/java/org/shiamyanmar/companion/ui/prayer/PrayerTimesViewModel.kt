package org.shiamyanmar.companion.ui.prayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.shiamyanmar.companion.R
import org.shiamyanmar.companion.data.location.LocationFetchResult
import org.shiamyanmar.companion.data.notifications.AzanAudioPlayer
import org.shiamyanmar.companion.data.preferences.UserPreferencesRepository
import org.shiamyanmar.companion.data.repository.PrayerTimesRepository
import org.shiamyanmar.companion.domain.model.AsrMethod
import org.shiamyanmar.companion.domain.model.AzanTone
import org.shiamyanmar.companion.domain.model.DailyPrayerSchedule
import org.shiamyanmar.companion.domain.model.HighLatitudeRule
import org.shiamyanmar.companion.domain.model.JafariMethodPreset
import org.shiamyanmar.companion.domain.model.LocationMode
import org.shiamyanmar.companion.domain.model.PrayerLocation
import org.shiamyanmar.companion.domain.model.UserPreferences
import org.shiamyanmar.companion.domain.prayer.CityCatalog

data class PrayerTimesUiState(
    val schedule: DailyPrayerSchedule? = null,
    val preferences: UserPreferences = UserPreferences(),
    val availableCities: List<PrayerLocation> = CityCatalog.cities,
    val hasLocationPermission: Boolean = false,
    val isRefreshingGps: Boolean = false,
    val gpsMessageRes: Int? = null,
    val isPreviewingAzan: Boolean = false,
    val showCityPickerDialog: Boolean = false,
    val showCalcConfigDialog: Boolean = false
)

private data class LocalControlsState(
    val hasLocationPermission: Boolean = false,
    val isRefreshingGps: Boolean = false,
    val gpsMessageRes: Int? = null,
    val isPreviewingAzan: Boolean = false,
    val showCityPickerDialog: Boolean = false,
    val showCalcConfigDialog: Boolean = false
)

class PrayerTimesViewModel(
    private val prayerTimesRepository: PrayerTimesRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val azanAudioPlayer: AzanAudioPlayer
) : ViewModel() {

    private val localControls = MutableStateFlow(
        LocalControlsState(hasLocationPermission = prayerTimesRepository.hasLocationPermission())
    )

    val uiState: StateFlow<PrayerTimesUiState> = combine(
        prayerTimesRepository.observeLiveSchedule(),
        preferencesRepository.preferencesFlow,
        localControls
    ) { schedule, prefs, controls ->
        PrayerTimesUiState(
            schedule = schedule,
            preferences = prefs,
            availableCities = prayerTimesRepository.getAvailableCities(),
            hasLocationPermission = controls.hasLocationPermission,
            isRefreshingGps = controls.isRefreshingGps,
            gpsMessageRes = controls.gpsMessageRes,
            isPreviewingAzan = controls.isPreviewingAzan,
            showCityPickerDialog = controls.showCityPickerDialog,
            showCalcConfigDialog = controls.showCalcConfigDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PrayerTimesUiState(
            schedule = prayerTimesRepository.calculateScheduleForPreferences(UserPreferences()),
            hasLocationPermission = prayerTimesRepository.hasLocationPermission()
        )
    )

    fun refreshPermissionState() {
        localControls.update {
            it.copy(hasLocationPermission = prayerTimesRepository.hasLocationPermission())
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        localControls.update {
            it.copy(
                hasLocationPermission = granted,
                gpsMessageRes = if (granted) null else R.string.prayer_gps_permission_needed
            )
        }
        if (granted) {
            fetchGpsAndActivate()
        }
    }

    fun requestOrRefreshGps() {
        viewModelScope.launch {
            preferencesRepository.setLocationMode(LocationMode.DEVICE_GPS)
            fetchGpsAndActivate()
        }
    }

    private fun fetchGpsAndActivate() {
        viewModelScope.launch {
            localControls.update {
                it.copy(
                    isRefreshingGps = true,
                    gpsMessageRes = null,
                    hasLocationPermission = prayerTimesRepository.hasLocationPermission()
                )
            }
            val result = prayerTimesRepository.refreshDeviceGpsLocation()
            val messageRes = when (result) {
                is LocationFetchResult.Success -> null
                LocationFetchResult.PermissionDenied -> R.string.prayer_gps_permission_needed
                LocationFetchResult.LocationServicesDisabled -> R.string.prayer_gps_disabled
                LocationFetchResult.Unavailable -> R.string.prayer_gps_unavailable
            }
            localControls.update {
                it.copy(
                    isRefreshingGps = false,
                    gpsMessageRes = messageRes,
                    hasLocationPermission = prayerTimesRepository.hasLocationPermission()
                )
            }
        }
    }

    fun selectCity(city: PrayerLocation) {
        viewModelScope.launch {
            preferencesRepository.selectManualCity(city)
            prayerTimesRepository.rescheduleNotificationsFromPreferences()
            localControls.update {
                it.copy(showCityPickerDialog = false, gpsMessageRes = null)
            }
        }
    }

    fun openCityPicker() {
        localControls.update { it.copy(showCityPickerDialog = true) }
    }

    fun dismissCityPicker() {
        localControls.update { it.copy(showCityPickerDialog = false) }
    }

    fun openCalcConfig() {
        localControls.update { it.copy(showCalcConfigDialog = true) }
    }

    fun dismissCalcConfig() {
        azanAudioPlayer.stop()
        localControls.update { it.copy(showCalcConfigDialog = false, isPreviewingAzan = false) }
    }

    fun selectPreset(preset: JafariMethodPreset) {
        viewModelScope.launch {
            preferencesRepository.setJafariPreset(preset)
            prayerTimesRepository.rescheduleNotificationsFromPreferences()
        }
    }

    fun updateCustomAngles(
        fajrAngle: Double,
        maghribAngle: Double,
        ishaAngle: Double,
        dhuhrOffsetMinutes: Int
    ) {
        viewModelScope.launch {
            preferencesRepository.setCustomJafariAngles(
                fajrAngle = fajrAngle,
                maghribAngle = maghribAngle,
                ishaAngle = ishaAngle,
                dhuhrOffsetMinutes = dhuhrOffsetMinutes
            )
            prayerTimesRepository.rescheduleNotificationsFromPreferences()
        }
    }

    fun selectAsrMethod(asrMethod: AsrMethod) {
        viewModelScope.launch {
            preferencesRepository.setAsrMethod(asrMethod)
            prayerTimesRepository.rescheduleNotificationsFromPreferences()
        }
    }

    fun selectHighLatitudeRule(rule: HighLatitudeRule) {
        viewModelScope.launch {
            preferencesRepository.setHighLatitudeRule(rule)
            prayerTimesRepository.rescheduleNotificationsFromPreferences()
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
            prayerTimesRepository.rescheduleNotificationsFromPreferences()
        }
    }

    fun setAzanAudioEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAzanAudioEnabled(enabled)
            prayerTimesRepository.rescheduleNotificationsFromPreferences()
        }
    }

    fun selectAzanTone(tone: AzanTone) {
        viewModelScope.launch {
            preferencesRepository.setSelectedAzanTone(tone)
            prayerTimesRepository.rescheduleNotificationsFromPreferences()
        }
    }

    fun toggleAzanPreview() {
        if (localControls.value.isPreviewingAzan) {
            azanAudioPlayer.stop()
            localControls.update { it.copy(isPreviewingAzan = false) }
        } else {
            val tone = uiState.value.preferences.selectedAzanTone
            localControls.update { it.copy(isPreviewingAzan = true) }
            azanAudioPlayer.play(tone) {
                localControls.update { it.copy(isPreviewingAzan = false) }
            }
        }
    }

    override fun onCleared() {
        azanAudioPlayer.stop()
        super.onCleared()
    }

    companion object {
        fun provideFactory(
            prayerTimesRepository: PrayerTimesRepository,
            preferencesRepository: UserPreferencesRepository,
            azanAudioPlayer: AzanAudioPlayer
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PrayerTimesViewModel(
                    prayerTimesRepository = prayerTimesRepository,
                    preferencesRepository = preferencesRepository,
                    azanAudioPlayer = azanAudioPlayer
                ) as T
            }
        }
    }
}
