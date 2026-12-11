package org.shiamyanmar.companion.ui.qibla

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.shiamyanmar.companion.R
import org.shiamyanmar.companion.core.designsystem.EmeraldLightAccent
import org.shiamyanmar.companion.core.designsystem.HighlightAmber
import org.shiamyanmar.companion.core.designsystem.SlateBorder
import org.shiamyanmar.companion.core.designsystem.SlatePanel
import org.shiamyanmar.companion.core.ui.DemoNoticeBanner
import org.shiamyanmar.companion.core.ui.ShiaMyanmarTopBar
import org.shiamyanmar.companion.core.ui.SlateDashboardCard

@Composable
fun QiblaScreen(
    viewModel: QiblaViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ShiaMyanmarTopBar(
                title = stringResource(R.string.module_qibla),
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
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier.size(168.dp),
                            shape = CircleShape,
                            color = SlatePanel,
                            border = BorderStroke(2.dp, SlateBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Explore,
                                    contentDescription = stringResource(R.string.module_qibla),
                                    tint = EmeraldLightAccent,
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = uiState.qiblaBearingDegrees?.let { "${it.toInt()}°" } ?: "--°",
                            style = MaterialTheme.typography.headlineMedium,
                            color = HighlightAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.qibla_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.82f)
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
