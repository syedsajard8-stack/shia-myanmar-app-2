package org.shiamyanmar.companion.ui.mafatih

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.shiamyanmar.companion.R

data class MafatihCategoryItem(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int
)

data class MafatihUiState(
    val categories: List<MafatihCategoryItem> = listOf(
        MafatihCategoryItem(
            id = "daily_duas",
            titleRes = R.string.mafatih_cat_daily_title,
            subtitleRes = R.string.mafatih_cat_daily_subtitle
        ),
        MafatihCategoryItem(
            id = "ziyarat",
            titleRes = R.string.mafatih_cat_ziyarat_title,
            subtitleRes = R.string.mafatih_cat_ziyarat_subtitle
        ),
        MafatihCategoryItem(
            id = "monthly_amal",
            titleRes = R.string.mafatih_cat_monthly_title,
            subtitleRes = R.string.mafatih_cat_monthly_subtitle
        ),
        MafatihCategoryItem(
            id = "special_occasions",
            titleRes = R.string.mafatih_cat_occasions_title,
            subtitleRes = R.string.mafatih_cat_occasions_subtitle
        ),
        MafatihCategoryItem(
            id = "recommended",
            titleRes = R.string.mafatih_cat_recommended_title,
            subtitleRes = R.string.mafatih_cat_recommended_subtitle
        )
    )
)

class MafatihViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MafatihUiState())
    val uiState: StateFlow<MafatihUiState> = _uiState.asStateFlow()
}
