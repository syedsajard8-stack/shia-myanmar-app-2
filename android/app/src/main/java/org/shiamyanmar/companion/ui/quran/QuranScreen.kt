package org.shiamyanmar.companion.ui.quran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.shiamyanmar.companion.R
import org.shiamyanmar.companion.core.designsystem.HighlightAmber
import org.shiamyanmar.companion.core.ui.ActionRowItem
import org.shiamyanmar.companion.core.ui.DemoNoticeBanner
import org.shiamyanmar.companion.core.ui.ShiaMyanmarTopBar
import org.shiamyanmar.companion.core.ui.SlateDashboardCard

@Composable
fun QuranScreen(
    viewModel: QuranViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ShiaMyanmarTopBar(
                title = stringResource(R.string.module_quran),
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
                SlateDashboardCard {
                    Text(
                        text = stringResource(R.string.module_quran),
                        style = MaterialTheme.typography.titleMedium,
                        color = HighlightAmber
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.quran_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(
                            R.string.quran_font_preview_label,
                            uiState.arabicFontSizeSp.toInt()
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            fontSize = uiState.arabicFontSizeSp.sp,
                            lineHeight = (uiState.arabicFontSizeSp * 1.6f).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.quran_dataset_note),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                ActionRowItem(
                    title = stringResource(R.string.quran_index_title),
                    subtitle = stringResource(R.string.quran_index_subtitle),
                    icon = Icons.Outlined.LibraryBooks,
                    onClick = {}
                )
            }

            item {
                ActionRowItem(
                    title = stringResource(R.string.quran_search_title),
                    subtitle = stringResource(R.string.quran_search_subtitle),
                    icon = Icons.Outlined.Search,
                    onClick = {}
                )
            }

            item {
                ActionRowItem(
                    title = stringResource(R.string.quran_bookmarks_title),
                    subtitle = stringResource(R.string.quran_bookmarks_subtitle),
                    icon = Icons.Outlined.BookmarkBorder,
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
