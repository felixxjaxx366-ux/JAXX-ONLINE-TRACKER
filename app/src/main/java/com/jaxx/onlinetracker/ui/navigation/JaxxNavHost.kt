package com.jaxx.onlinetracker.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jaxx.onlinetracker.ui.screens.ContactsScreen
import com.jaxx.onlinetracker.ui.screens.DashboardScreen
import com.jaxx.onlinetracker.ui.screens.HistoryScreen
import com.jaxx.onlinetracker.ui.screens.MonitoringScreen
import com.jaxx.onlinetracker.ui.screens.SettingsScreen
import com.jaxx.onlinetracker.ui.screens.StatsScreen
import com.jaxx.onlinetracker.ui.theme.JaxxObsidian
import com.jaxx.onlinetracker.ui.viewmodel.ContactsViewModel
import com.jaxx.onlinetracker.ui.viewmodel.DashboardViewModel
import com.jaxx.onlinetracker.ui.viewmodel.HistoryViewModel
import com.jaxx.onlinetracker.ui.viewmodel.JaxxViewModelFactory
import com.jaxx.onlinetracker.ui.viewmodel.MonitoringViewModel
import com.jaxx.onlinetracker.ui.viewmodel.SettingsViewModel
import com.jaxx.onlinetracker.ui.viewmodel.StatsViewModel

@Composable
fun JaxxNavHost(factory: JaxxViewModelFactory) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: JaxxDestination.DASHBOARD.route

    val navigateTo: (JaxxDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = JaxxObsidian,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = Color(0xFF0A0A10)) {
                        JaxxDestination.entries.forEach { dest ->
                            NavigationBarItem(
                                selected = currentRoute == dest.route,
                                onClick = { navigateTo(dest) },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = {
                                    Text(
                                        text = dest.label,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = Color(0xFF0A0A10)) {
                        JaxxDestination.entries.forEach { dest ->
                            NavigationRailItem(
                                selected = currentRoute == dest.route,
                                onClick = { navigateTo(dest) },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label, maxLines = 1) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = JaxxDestination.DASHBOARD.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(JaxxDestination.DASHBOARD.route) {
                        val vm: DashboardViewModel = viewModel(factory = factory)
                        DashboardScreen(viewModel = vm, onNavigate = navigateTo)
                    }
                    composable(JaxxDestination.CONTACTS.route) {
                        val vm: ContactsViewModel = viewModel(factory = factory)
                        ContactsScreen(viewModel = vm)
                    }
                    composable(JaxxDestination.MONITORING.route) {
                        val vm: MonitoringViewModel = viewModel(factory = factory)
                        MonitoringScreen(viewModel = vm)
                    }
                    composable(JaxxDestination.HISTORY.route) {
                        val vm: HistoryViewModel = viewModel(factory = factory)
                        HistoryScreen(viewModel = vm)
                    }
                    composable(JaxxDestination.STATS.route) {
                        val vm: StatsViewModel = viewModel(factory = factory)
                        StatsScreen(viewModel = vm)
                    }
                    composable(JaxxDestination.SETTINGS.route) {
                        val vm: SettingsViewModel = viewModel(factory = factory)
                        SettingsScreen(viewModel = vm)
                    }
                }
            }
        }
    }
}
