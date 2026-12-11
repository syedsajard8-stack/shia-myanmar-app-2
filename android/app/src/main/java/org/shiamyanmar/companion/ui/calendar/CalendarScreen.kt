package org.shiamyanmar.companion.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.shiamyanmar.companion.R
import org.shiamyanmar.companion.core.designsystem.HighlightAmber
import org.shiamyanmar.companion.core.ui.DemoNoticeBanner
import org.shiamyanmar.companion.core.ui.ShiaMyanmarTopBar
import org.shiamyanmar.companion.core.ui.SlateDashboardCard

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ShiaMyanmarTopBar(
                title = stringResource(R.string.module_calendar),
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SlateDashboardCard {
                    Text(
                        text = stringResource(R.string.module_calendar),
                        style = MaterialTheme.typography.titleMedium,
                        color = HighlightAmber
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.calendar_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isHijri = uiState.viewMode == CalendarViewMode.HIJRI
                    if (isHijri) {
                        Button(
                            onClick = { viewModel.setViewMode(CalendarViewMode.HIJRI) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(stringResource(R.string.calendar_hijri_view))
                        }
                        OutlinedButton(
                            onClick = { viewModel.setViewMode(CalendarViewMode.GREGORIAN) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.calendar_gregorian_view))
                        }
                    } else {
                        OutlinedButton(
                            onClick = { viewModel.setViewMode(CalendarViewMode.HIJRI) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.calendar_hijri_view))
                        }
                        Button(
                            onClick = { viewModel.setViewMode(CalendarViewMode.GREGORIAN) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(stringResource(R.string.calendar_gregorian_view))
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (uiState.viewMode == CalendarViewMode.HIJRI) {
                                stringResource(R.string.calendar_hijri_shell_title)
                            } else {
                                stringResource(R.string.calendar_gregorian_shell_title)
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.calendar_shell_body, uiState.hijriAdjustmentDays),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                DemoNoticeBanner(
                    title = stringResource(R.string.demo_banner_title),
                    body = stringResource(R.string.pending_phase2_notice)
                )
            }
        }
    }
}
