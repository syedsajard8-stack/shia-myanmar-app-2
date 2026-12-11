package org.shiamyanmar.companion.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.shiamyanmar.companion.AppContainer
import org.shiamyanmar.companion.ui.calendar.CalendarScreen
import org.shiamyanmar.companion.ui.calendar.CalendarViewModel
import org.shiamyanmar.companion.ui.home.HomeScreen
import org.shiamyanmar.companion.ui.home.HomeViewModel
import org.shiamyanmar.companion.ui.mafatih.MafatihScreen
import org.shiamyanmar.companion.ui.mafatih.MafatihViewModel
import org.shiamyanmar.companion.ui.prayer.PrayerTimesScreen
import org.shiamyanmar.companion.ui.prayer.PrayerTimesViewModel
import org.shiamyanmar.companion.ui.qibla.QiblaScreen
import org.shiamyanmar.companion.ui.qibla.QiblaViewModel
import org.shiamyanmar.companion.ui.quran.QuranScreen
import org.shiamyanmar.companion.ui.quran.QuranViewModel
import org.shiamyanmar.companion.ui.settings.SettingsScreen
import org.shiamyanmar.companion.ui.settings.SettingsViewModel

@Composable
fun ShiaMyanmarNavHost(appContainer: AppContainer) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = AppDestination.bottomNavDestinations.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    AppDestination.bottomNavDestinations.forEach { destination ->
                        val selected = currentRoute == destination.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = stringResource(destination.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(destination.labelRes),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppDestination.Home.route) {
                val vm: HomeViewModel = viewModel(
                    factory = HomeViewModel.provideFactory(
                        appContainer.userPreferencesRepository,
                        appContainer.prayerTimesRepository
                    )
                )
                HomeScreen(
                    viewModel = vm,
                    onNavigateToCalendar = { navController.navigate(AppDestination.Calendar.route) },
                    onNavigateToPrayerTimes = { navController.navigate(AppDestination.PrayerTimes.route) },
                    onNavigateToQibla = { navController.navigate(AppDestination.Qibla.route) },
                    onNavigateToQuran = { navController.navigate(AppDestination.Quran.route) },
                    onNavigateToMafatih = { navController.navigate(AppDestination.Mafatih.route) }
                )
            }

            composable(AppDestination.Calendar.route) {
                val vm: CalendarViewModel = viewModel(
                    factory = CalendarViewModel.provideFactory(appContainer.userPreferencesRepository)
                )
                CalendarScreen(
                    viewModel = vm,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppDestination.PrayerTimes.route) {
                val vm: PrayerTimesViewModel = viewModel(
                    factory = PrayerTimesViewModel.provideFactory(
                        appContainer.prayerTimesRepository,
                        appContainer.userPreferencesRepository,
                        appContainer.azanAudioPlayer
                    )
                )
                PrayerTimesScreen(
                    viewModel = vm,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppDestination.Qibla.route) {
                val vm: QiblaViewModel = viewModel()
                QiblaScreen(
                    viewModel = vm,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppDestination.Quran.route) {
                val vm: QuranViewModel = viewModel(
                    factory = QuranViewModel.provideFactory(appContainer.userPreferencesRepository)
                )
                QuranScreen(
                    viewModel = vm,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppDestination.Mafatih.route) {
                val vm: MafatihViewModel = viewModel()
                MafatihScreen(
                    viewModel = vm,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppDestination.Settings.route) {
                val vm: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.provideFactory(
                        appContainer.userPreferencesRepository,
                        appContainer.prayerTimesRepository
                    )
                )
                SettingsScreen(
                    viewModel = vm,
                    onOpenPrayerTimes = { navController.navigate(AppDestination.PrayerTimes.route) }
                )
            }
        }
    }
}
