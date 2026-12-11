package org.shiamyanmar.companion.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import org.shiamyanmar.companion.R

sealed class AppDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    data object Home : AppDestination("home", R.string.nav_home, Icons.Outlined.Home)
    data object Calendar : AppDestination("calendar", R.string.nav_calendar, Icons.Outlined.CalendarMonth)
    data object PrayerTimes : AppDestination("prayer_times", R.string.module_prayer, Icons.Outlined.Schedule)
    data object Qibla : AppDestination("qibla", R.string.module_qibla, Icons.Outlined.Explore)
    data object Quran : AppDestination("quran", R.string.nav_quran, Icons.Outlined.MenuBook)
    data object Mafatih : AppDestination("mafatih", R.string.nav_mafatih, Icons.Outlined.AutoStories)
    data object Settings : AppDestination("settings", R.string.nav_settings, Icons.Outlined.Settings)

    companion object {
        val bottomNavDestinations = listOf(Home, Calendar, Quran, Mafatih, Settings)
    }
}
