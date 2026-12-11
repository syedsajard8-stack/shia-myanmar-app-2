package org.shiamyanmar.companion.ui.prayer

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.shiamyanmar.companion.R
import org.shiamyanmar.companion.core.designsystem.EmeraldLightAccent
import org.shiamyanmar.companion.core.designsystem.EmeraldPrimary
import org.shiamyanmar.companion.core.designsystem.HighlightAmber
import org.shiamyanmar.companion.core.designsystem.HighlightOrange
import org.shiamyanmar.companion.core.designsystem.SlateBorder
import org.shiamyanmar.companion.core.designsystem.SlateDeep
import org.shiamyanmar.companion.core.designsystem.SlateMutedText
import org.shiamyanmar.companion.core.designsystem.SlatePanel
import org.shiamyanmar.companion.core.designsystem.WarmAmberSoft
import org.shiamyanmar.companion.core.ui.DemoNoticeBanner
import org.shiamyanmar.companion.core.ui.ShiaMyanmarTopBar
import org.shiamyanmar.companion.core.ui.SlateDashboardCard
import org.shiamyanmar.companion.domain.model.AsrMethod
import org.shiamyanmar.companion.domain.model.AzanTone
import org.shiamyanmar.companion.domain.model.HighLatitudeRule
import org.shiamyanmar.companion.domain.model.JafariMethodPreset
import org.shiamyanmar.companion.domain.model.LocationMode
import org.shiamyanmar.companion.domain.model.PolarStatus
import org.shiamyanmar.companion.domain.model.PrayerAvailabilityStatus
import org.shiamyanmar.companion.domain.model.PrayerLocation
import org.shiamyanmar.companion.domain.model.PrayerName
import org.shiamyanmar.companion.domain.model.UserPreferences

@Composable
fun PrayerTimesScreen(
    viewModel: PrayerTimesViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val schedule = uiState.schedule
    val prefs = uiState.preferences

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setNotificationsEnabled(granted)
    }

    LaunchedEffect(Unit) {
        viewModel.refreshPermissionState()
    }

    val launchGpsRequest = {
        if (uiState.hasLocationPermission) {
            viewModel.requestOrRefreshGps()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ShiaMyanmarTopBar(
                title = stringResource(R.string.module_prayer),
                showBack = true,
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                val activeCityLabel = schedule?.location?.displayTitle
                    ?: if (prefs.locationMode == LocationMode.DEVICE_GPS) {
                        stringResource(R.string.prayer_mode_gps)
                    } else {
                        prefs.preferredCity
                    }
                val presetTitle = when (prefs.jafariPreset) {
                    JafariMethodPreset.LEVA_QUM -> stringResource(R.string.prayer_preset_leva_qum)
                    JafariMethodPreset.TEHRAN -> stringResource(R.string.prayer_preset_tehran)
                    JafariMethodPreset.CUSTOM -> stringResource(R.string.prayer_preset_custom)
                }
                val config = prefs.toPrayerCalculationConfig()
                val anglesText = stringResource(
                    R.string.prayer_angles_summary,
                    config.fajrAngle,
                    config.maghribAngle,
                    config.ishaAngle
                )
                val asrText = when (prefs.asrMethod) {
                    AsrMethod.STANDARD -> stringResource(R.string.prayer_asr_standard)
                    AsrMethod.HANAFI -> stringResource(R.string.prayer_asr_hanafi)
                }

                SlateDashboardCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (prefs.locationMode == LocationMode.DEVICE_GPS) {
                                    Icons.Outlined.MyLocation
                                } else {
                                    Icons.Outlined.LocationOn
                                },
                                contentDescription = null,
                                tint = EmeraldLightAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = activeCityLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = HighlightAmber,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (schedule != null) {
                            Text(
                                text = schedule.utcOffsetFormatted,
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateMutedText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    if (schedule != null) {
                        Text(
                            text = "${schedule.formattedGregorianDate} • ${schedule.timeZoneId}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = presetTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.90f),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "$anglesText • $asrText",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = SlateBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    when (schedule?.availabilityStatus) {
                        PrayerAvailabilityStatus.AVAILABLE -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(R.string.next_prayer_live_label),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SlateMutedText
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = schedule.nextPrayer?.let { stringResource(prayerNameRes(it)) }
                                            ?: stringResource(R.string.prayer_unavailable_short),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = schedule.nextPrayerFormattedTime ?: "--:--",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = HighlightOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = schedule.countdownText ?: "--:--:--",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = HighlightAmber,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        PrayerAvailabilityStatus.UNAVAILABLE_GPS_PERMISSION -> {
                            Text(
                                text = stringResource(R.string.prayer_gps_permission_needed),
                                style = MaterialTheme.typography.bodyMedium,
                                color = HighlightAmber
                            )
                        }

                        PrayerAvailabilityStatus.UNAVAILABLE_POLAR -> {
                            val polarMsg = if (schedule.polarStatus == PolarStatus.POLAR_CONTINUOUS_DAY) {
                                stringResource(R.string.prayer_polar_day)
                            } else {
                                stringResource(R.string.prayer_polar_night)
                            }
                            Text(
                                text = polarMsg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = HighlightAmber
                            )
                        }

                        else -> {
                            Text(
                                text = stringResource(R.string.prayer_location_unavailable),
                                style = MaterialTheme.typography.bodyMedium,
                                color = HighlightAmber
                            )
                        }
                    }
                }
            }

            // Location & Calculation action controls
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.openCityPicker() },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationCity,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.prayer_change_city),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = launchGpsRequest,
                        modifier = Modifier.weight(1f),
                        enabled = !uiState.isRefreshingGps,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = if (prefs.locationMode == LocationMode.DEVICE_GPS) {
                                Icons.Outlined.Refresh
                            } else {
                                Icons.Outlined.MyLocation
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isRefreshingGps) {
                                stringResource(R.string.prayer_gps_updating)
                            } else if (prefs.locationMode == LocationMode.DEVICE_GPS) {
                                stringResource(R.string.prayer_refresh_gps)
                            } else {
                                stringResource(R.string.prayer_use_gps)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.openCalcConfig() },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.prayer_calc_settings),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Explicit status warnings (GPS permission, GPS unavailable, High-latitude adjusted, Polar)
            val warningRes: Int? = uiState.gpsMessageRes ?: when {
                schedule?.availabilityStatus == PrayerAvailabilityStatus.UNAVAILABLE_GPS_PERMISSION ->
                    R.string.prayer_gps_permission_needed
                schedule?.availabilityStatus == PrayerAvailabilityStatus.UNAVAILABLE_LOCATION ->
                    R.string.prayer_location_unavailable
                schedule?.availabilityStatus == PrayerAvailabilityStatus.UNAVAILABLE_POLAR ->
                    if (schedule.polarStatus == PolarStatus.POLAR_CONTINUOUS_DAY) {
                        R.string.prayer_polar_day
                    } else {
                        R.string.prayer_polar_night
                    }
                schedule?.polarStatus == PolarStatus.HIGH_LATITUDE_ADJUSTED ->
                    R.string.prayer_high_lat_applied
                else -> null
            }

            if (warningRes != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = WarmAmberSoft,
                        border = BorderStroke(1.dp, HighlightAmber.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = HighlightOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(warningRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateDeep,
                                modifier = Modifier.weight(1f)
                            )
                            if (warningRes == R.string.prayer_gps_permission_needed) {
                                TextButton(onClick = launchGpsRequest) {
                                    Text(stringResource(R.string.action_grant_permission))
                                }
                            }
                        }
                    }
                }
            }

            // 6 Prayer Time Rows (exact card rhythm preserved)
            val entries = schedule?.entries.orEmpty()
            items(entries, key = { it.prayer.id }) { entry ->
                val isHighlighted = entry.isNext
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isHighlighted) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = if (isHighlighted) 1.5.dp else 1.dp,
                        color = if (isHighlighted) EmeraldPrimary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(prayerNameRes(entry.prayer)),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isHighlighted) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmeraldPrimary
                                ) {
                                    Text(
                                        text = stringResource(R.string.prayer_next_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = entry.formattedTime ?: stringResource(R.string.prayer_unavailable_short),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (entry.formattedTime == null) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else if (isHighlighted) {
                                EmeraldPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }

            // Sunset + Jafari Midnight summary card when available
            if (schedule?.availabilityStatus == PrayerAvailabilityStatus.AVAILABLE &&
                (schedule.sunsetFormatted != null || schedule.jafariMidnightFormatted != null)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.prayer_sunset_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = schedule.sunsetFormatted ?: "--:--",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = stringResource(R.string.prayer_midnight_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = schedule.jafariMidnightFormatted ?: "--:--",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            item {
                val locLabel = schedule?.location?.displayTitle ?: prefs.preferredCity
                val tzLabel = schedule?.utcOffsetFormatted ?: ""
                DemoNoticeBanner(
                    title = stringResource(R.string.module_prayer),
                    body = stringResource(R.string.prayer_offline_verified_note, locLabel, tzLabel)
                )
            }
        }
    }

    if (uiState.showCityPickerDialog) {
        CityPickerDialog(
            cities = uiState.availableCities,
            selectedCityId = prefs.selectedCityId,
            onSelectCity = { viewModel.selectCity(it) },
            onUseGps = {
                viewModel.dismissCityPicker()
                launchGpsRequest()
            },
            onDismiss = { viewModel.dismissCityPicker() }
        )
    }

    if (uiState.showCalcConfigDialog) {
        PrayerConfigDialog(
            prefs = prefs,
            isPreviewingAzan = uiState.isPreviewingAzan,
            onSelectPreset = { viewModel.selectPreset(it) },
            onApplyCustomAngles = { fajr, maghrib, isha, dhuhrOffset ->
                viewModel.updateCustomAngles(fajr, maghrib, isha, dhuhrOffset)
            },
            onSelectAsr = { viewModel.selectAsrMethod(it) },
            onSelectHighLat = { viewModel.selectHighLatitudeRule(it) },
            onToggleNotifications = { enabled ->
                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.setNotificationsEnabled(enabled)
                }
            },
            onToggleAzanAudio = { viewModel.setAzanAudioEnabled(it) },
            onSelectAzanTone = { viewModel.selectAzanTone(it) },
            onToggleAzanPreview = { viewModel.toggleAzanPreview() },
            onDismiss = { viewModel.dismissCalcConfig() }
        )
    }
}

@Composable
private fun CityPickerDialog(
    cities: List<PrayerLocation>,
    selectedCityId: String,
    onSelectCity: (PrayerLocation) -> Unit,
    onUseGps: () -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(cities, query) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) cities
        else cities.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                it.country.contains(trimmed, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.prayer_change_city)) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onUseGps,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.prayer_use_gps))
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    placeholder = { Text(stringResource(R.string.prayer_city_search_hint)) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .height(260.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    filtered.forEach { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCity(city) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = city.id == selectedCityId,
                                onClick = { onSelectCity(city) }
                            )
                            Column {
                                Text(
                                    text = city.displayTitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = city.timeZoneId,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )
}

@Composable
private fun PrayerConfigDialog(
    prefs: UserPreferences,
    isPreviewingAzan: Boolean,
    onSelectPreset: (JafariMethodPreset) -> Unit,
    onApplyCustomAngles: (Double, Double, Double, Int) -> Unit,
    onSelectAsr: (AsrMethod) -> Unit,
    onSelectHighLat: (HighLatitudeRule) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleAzanAudio: (Boolean) -> Unit,
    onSelectAzanTone: (AzanTone) -> Unit,
    onToggleAzanPreview: () -> Unit,
    onDismiss: () -> Unit
) {
    var fajrAngle by remember(prefs.customFajrAngle) { mutableDoubleStateOf(prefs.customFajrAngle) }
    var maghribAngle by remember(prefs.customMaghribAngle) { mutableDoubleStateOf(prefs.customMaghribAngle) }
    var ishaAngle by remember(prefs.customIshaAngle) { mutableDoubleStateOf(prefs.customIshaAngle) }
    var dhuhrOffset by remember(prefs.dhuhrOffsetMinutes) { mutableIntStateOf(prefs.dhuhrOffsetMinutes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.prayer_calc_settings)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_prayer_calc),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                JafariMethodPreset.entries.forEach { preset ->
                    val label = when (preset) {
                        JafariMethodPreset.LEVA_QUM -> stringResource(R.string.prayer_preset_leva_qum)
                        JafariMethodPreset.TEHRAN -> stringResource(R.string.prayer_preset_tehran)
                        JafariMethodPreset.CUSTOM -> stringResource(R.string.prayer_preset_custom)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPreset(preset) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = prefs.jafariPreset == preset,
                            onClick = { onSelectPreset(preset) }
                        )
                        Text(text = label, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                if (prefs.jafariPreset == JafariMethodPreset.CUSTOM) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.prayer_fajr_angle, fajrAngle),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = fajrAngle.toFloat(),
                            onValueChange = { fajrAngle = ((it * 2).toInt() / 2.0) },
                            valueRange = 12f..20f
                        )
                        Text(
                            text = stringResource(R.string.prayer_maghrib_angle, maghribAngle),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = maghribAngle.toFloat(),
                            onValueChange = { maghribAngle = ((it * 2).toInt() / 2.0) },
                            valueRange = 0f..6f
                        )
                        Text(
                            text = stringResource(R.string.prayer_isha_angle, ishaAngle),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = ishaAngle.toFloat(),
                            onValueChange = { ishaAngle = ((it * 2).toInt() / 2.0) },
                            valueRange = 12f..20f
                        )
                        Text(
                            text = stringResource(R.string.prayer_dhuhr_offset, dhuhrOffset),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = dhuhrOffset.toFloat(),
                            onValueChange = { dhuhrOffset = it.toInt() },
                            valueRange = 0f..10f
                        )
                        Button(
                            onClick = {
                                onApplyCustomAngles(fajrAngle, maghribAngle, ishaAngle, dhuhrOffset)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.action_apply))
                        }
                    }
                }

                HorizontalDivider()

                Text(
                    text = stringResource(R.string.prayer_asr_method_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = prefs.asrMethod == AsrMethod.STANDARD,
                        onClick = { onSelectAsr(AsrMethod.STANDARD) },
                        label = { Text(stringResource(R.string.prayer_asr_standard)) }
                    )
                    FilterChip(
                        selected = prefs.asrMethod == AsrMethod.HANAFI,
                        onClick = { onSelectAsr(AsrMethod.HANAFI) },
                        label = { Text(stringResource(R.string.prayer_asr_hanafi)) }
                    )
                }

                HorizontalDivider()

                Text(
                    text = stringResource(R.string.prayer_high_lat_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                HighLatitudeRule.entries.forEach { rule ->
                    val label = when (rule) {
                        HighLatitudeRule.ANGLE_BASED -> stringResource(R.string.prayer_high_lat_angle)
                        HighLatitudeRule.NIGHT_MIDDLE -> stringResource(R.string.prayer_high_lat_middle)
                        HighLatitudeRule.ONE_SEVENTH -> stringResource(R.string.prayer_high_lat_seventh)
                        HighLatitudeRule.NONE -> stringResource(R.string.prayer_high_lat_none)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectHighLat(rule) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = prefs.highLatitudeRule == rule,
                            onClick = { onSelectHighLat(rule) }
                        )
                        Text(text = label, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.settings_notifications),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(
                        checked = prefs.notificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.prayer_azan_audio_label),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(
                        checked = prefs.azanAudioEnabled,
                        onCheckedChange = onToggleAzanAudio
                    )
                }

                if (prefs.azanAudioEnabled) {
                    Text(
                        text = stringResource(R.string.prayer_azan_tone_label),
                        style = MaterialTheme.typography.labelMedium
                    )
                    AzanTone.entries.forEach { tone ->
                        val label = when (tone) {
                            AzanTone.SYSTEM_NOTIFICATION -> stringResource(R.string.prayer_azan_tone_notification)
                            AzanTone.SYSTEM_ALARM_CHIME -> stringResource(R.string.prayer_azan_tone_alarm)
                            AzanTone.SILENT_VISUAL -> stringResource(R.string.prayer_azan_tone_silent)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectAzanTone(tone) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = prefs.selectedAzanTone == tone,
                                onClick = { onSelectAzanTone(tone) }
                            )
                            Text(text = label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    OutlinedButton(
                        onClick = onToggleAzanPreview,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (isPreviewingAzan) Icons.Outlined.Stop else Icons.Outlined.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isPreviewingAzan) {
                                stringResource(R.string.prayer_azan_stop)
                            } else {
                                stringResource(R.string.prayer_azan_preview)
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )
}

fun prayerNameRes(prayer: PrayerName): Int = when (prayer) {
    PrayerName.FAJR -> R.string.prayer_fajr
    PrayerName.SUNRISE -> R.string.prayer_sunrise
    PrayerName.DHUHR -> R.string.prayer_dhuhr
    PrayerName.ASR -> R.string.prayer_asr
    PrayerName.MAGHRIB -> R.string.prayer_maghrib
    PrayerName.ISHA -> R.string.prayer_isha
}
