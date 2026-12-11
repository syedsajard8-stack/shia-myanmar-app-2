package org.shiamyanmar.companion.ui.mafatih

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import org.shiamyanmar.companion.core.ui.ActionRowItem
import org.shiamyanmar.companion.core.ui.DemoNoticeBanner
import org.shiamyanmar.companion.core.ui.ShiaMyanmarTopBar
import org.shiamyanmar.companion.core.ui.SlateDashboardCard

@Composable
fun MafatihScreen(
    viewModel: MafatihViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ShiaMyanmarTopBar(
                title = stringResource(R.string.module_mafatih),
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SlateDashboardCard {
                    Text(
                        text = stringResource(R.string.module_mafatih),
                        style = MaterialTheme.typography.titleMedium,
                        color = HighlightAmber
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.mafatih_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            items(uiState.categories, key = { it.id }) { category ->
                ActionRowItem(
                    title = stringResource(category.titleRes),
                    subtitle = stringResource(category.subtitleRes),
                    icon = Icons.Outlined.AutoStories,
                    onClick = {}
                )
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
