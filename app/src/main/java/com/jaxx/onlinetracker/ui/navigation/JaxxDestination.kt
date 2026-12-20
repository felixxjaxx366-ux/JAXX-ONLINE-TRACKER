package com.jaxx.onlinetracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class JaxxDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    DASHBOARD("dashboard", "Dashboard", Icons.Outlined.Dashboard),
    CONTACTS("contacts", "Contactos", Icons.Outlined.Contacts),
    MONITORING("monitoring", "Monitorizar", Icons.Outlined.Radar),
    HISTORY("history", "Histórico", Icons.Outlined.History),
    STATS("stats", "Estatísticas", Icons.Outlined.Analytics),
    SETTINGS("settings", "Definições", Icons.Outlined.Settings)
}
