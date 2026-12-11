package org.shiamyanmar.companion.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.shiamyanmar.companion.R
import org.shiamyanmar.companion.core.designsystem.EmeraldLightAccent
import org.shiamyanmar.companion.core.designsystem.EmeraldPrimary
import org.shiamyanmar.companion.core.designsystem.HighlightAmber
import org.shiamyanmar.companion.core.designsystem.HighlightOrange
import org.shiamyanmar.companion.core.designsystem.SlateBorder
import org.shiamyanmar.companion.core.designsystem.SlateMutedText
import org.shiamyanmar.companion.core.designsystem.SlatePanel
import org.shiamyanmar.companion.core.ui.DemoNoticeBanner
import org.shiamyanmar.companion.core.ui.ModuleQuickTile
import org.shiamyanmar.companion.core.ui.SectionHeader
import org.shiamyanmar.companion.core.ui.SlateDashboardCard
import org.shiamyanmar.companion.domain.model.PolarStatus
import org.shiamyanmar.companion.domain.model.PrayerAvailabilityStatus
import org.shiamyanmar.companion.ui.prayer.prayerNameRes

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToCalendar: () -> Unit,
    onNavigateToPrayerTimes: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToQuran: () -> Unit,
    onNavigateToMafatih: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val schedule = uiState.prayerSchedule

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(EmeraldPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NightsStay,
                        contentDescription = stringResource(R.string.app_name),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            DemoNoticeBanner(
                title = stringResource(R.string.home_banner_title),
                body = stringResource(R.string.home_banner_body)
            )
        }

        item {
            SlateDashboardCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.hijri_pending_phase22),
                            style = MaterialTheme.typography.titleMedium,
                            color = HighlightAmber,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = schedule?.formattedGregorianDate
                                ?: stringResource(R.string.sample_gregorian_date),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = EmeraldLightAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = uiState.preferredCity,
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateMutedText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = SlateBorder)
                Spacer(modifier = Modifier.height(16.dp))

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
                                    color = HighlightAmber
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

                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SlatePanel
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        schedule?.entries.orEmpty().forEach { entry ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(prayerNameRes(entry.prayer)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entry.isNext) HighlightAmber else SlateMutedText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = entry.formattedTime ?: "--:--",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (entry.isNext) Color.White else Color.White.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = stringResource(R.string.quick_access_title))
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModuleQuickTile(
                        title = stringResource(R.string.module_calendar),
                        icon = Icons.Outlined.CalendarMonth,
                        onClick = onNavigateToCalendar,
                        modifier = Modifier.weight(1f)
                    )
                    ModuleQuickTile(
                        title = stringResource(R.string.module_prayer),
                        icon = Icons.Outlined.Schedule,
                        onClick = onNavigateToPrayerTimes,
                        modifier = Modifier.weight(1f)
                    )
                    ModuleQuickTile(
                        title = stringResource(R.string.module_qibla),
                        icon = Icons.Outlined.Explore,
                        onClick = onNavigateToQibla,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModuleQuickTile(
                        title = stringResource(R.string.module_quran),
                        icon = Icons.Outlined.MenuBook,
                        onClick = onNavigateToQuran,
                        modifier = Modifier.weight(1f)
                    )
                    ModuleQuickTile(
                        title = stringResource(R.string.module_mafatih),
                        icon = Icons.Outlined.AutoStories,
                        onClick = onNavigateToMafatih,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
