package com.adnan.tara.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adnan.tara.ui.theme.DarkBackground
import com.adnan.tara.ui.theme.ElectricBlue
import com.adnan.tara.ui.theme.TextSecondary

sealed class NavItem(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : NavItem("dashboard", "Dashboard", Icons.Default.Dashboard)
    object Scanner : NavItem("scanner", "Scanner", Icons.Default.QrCodeScanner)
    object Courses : NavItem("courses", "Courses", Icons.Default.MenuBook)
    object Generator : NavItem("generator", "Generator", Icons.Default.AutoAwesome)
    object Gallery : NavItem("gallery", "Gallery", Icons.Default.PhotoLibrary)
    object AutoPilot : NavItem("autopilot", "Auto-Pilot", Icons.Default.Schedule)
    object Settings : NavItem("settings", "Settings", Icons.Default.Settings)
}

val bottomNavItems = listOf(
    NavItem.Dashboard,
    NavItem.Scanner,
    NavItem.Courses,
    NavItem.Generator,
    NavItem.Gallery,
    NavItem.AutoPilot,
    NavItem.Settings
)

@Composable
fun BottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = DarkBackground,
        contentColor = ElectricBlue,
        tonalElevation = 12.dp
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = if (selected) ElectricBlue else TextSecondary
                    )
                },
                label = {
                    Text(
                        text = item.title,
                        color = if (selected) ElectricBlue else TextSecondary,
                        fontSize = 10.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = ElectricBlue.copy(alpha = 0.15f)
                )
            )
        }
    }
}
