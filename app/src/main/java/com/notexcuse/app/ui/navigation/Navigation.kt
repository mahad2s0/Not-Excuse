package com.notexcuse.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Security
import androidx.compose.ui.graphics.vector.ImageVector

object Routes {
    const val HOME = "home"
    const val MY_APPS = "my_apps"
    const val SECURITY = "security"
    const val MENU = "menu"
}

enum class BottomNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    HOME(Routes.HOME, "Home", Icons.Rounded.Home, "nav_home"),
    MY_APPS(Routes.MY_APPS, "My Apps", Icons.Rounded.Apps, "nav_my_apps"),
    SECURITY(Routes.SECURITY, "Security", Icons.Rounded.Security, "nav_security"),
    MENU(Routes.MENU, "Menu", Icons.Rounded.Menu, "nav_menu")
}
