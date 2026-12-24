package com.notexcuse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.notexcuse.app.core.Constants
import com.notexcuse.app.service.UsageMonitorForegroundService
import com.notexcuse.app.ui.home.HomeScreen
import com.notexcuse.app.ui.home.HomeViewModel
import com.notexcuse.app.ui.menu.MenuScreen
import com.notexcuse.app.ui.myapps.MyAppsScreen
import com.notexcuse.app.ui.myapps.MyAppsViewModel
import com.notexcuse.app.ui.navigation.BottomNavDestination
import com.notexcuse.app.ui.navigation.Routes
import com.notexcuse.app.ui.security.SecurityScreen
import com.notexcuse.app.ui.security.SecurityViewModel
import com.notexcuse.app.ui.theme.NeColors
import com.notexcuse.app.ui.theme.NotExcuseTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as NotExcuseApplication
        UsageMonitorForegroundService.startOrRefresh(this, Constants.ACTION_RECONCILE_STATE)

        setContent {
            NotExcuseTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME

                val navigateTo: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = NeColors.Surface,
                                    tonalElevation = 0.dp
                                ) {
                                    BottomNavDestination.entries.forEach { dest ->
                                        NavigationBarItem(
                                            selected = currentRoute == dest.route,
                                            onClick = { navigateTo(dest.route) },
                                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                                            label = { Text(dest.label, maxLines = 1) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = NeColors.Emerald,
                                                selectedTextColor = NeColors.Emerald,
                                                indicatorColor = NeColors.EmeraldSoft,
                                                unselectedIconColor = NeColors.TextSecondary,
                                                unselectedTextColor = NeColors.TextSecondary
                                            ),
                                            modifier = Modifier.testTag(dest.testTag)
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
                                NavigationRail(containerColor = NeColors.Surface) {
                                    BottomNavDestination.entries.forEach { dest ->
                                        NavigationRailItem(
                                            selected = currentRoute == dest.route,
                                            onClick = { navigateTo(dest.route) },
                                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                                            label = { Text(dest.label, maxLines = 1) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = NeColors.Emerald,
                                                selectedTextColor = NeColors.Emerald,
                                                indicatorColor = NeColors.EmeraldSoft,
                                                unselectedIconColor = NeColors.TextSecondary,
                                                unselectedTextColor = NeColors.TextSecondary
                                            ),
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                            }

                            NavHost(
                                navController = navController,
                                startDestination = Routes.HOME,
                                modifier = Modifier.weight(1f)
                            ) {
                                composable(Routes.HOME) {
                                    val homeVm: HomeViewModel = viewModel(
                                        factory = HomeViewModel.factory(
                                            app.container.repository,
                                            app.container.permissionChecker,
                                            app.container.timeProvider
                                        )
                                    )
                                    HomeScreen(
                                        viewModel = homeVm,
                                        onNavigateToMyApps = { navigateTo(Routes.MY_APPS) },
                                        onNavigateToSecurity = { navigateTo(Routes.SECURITY) }
                                    )
                                }
                                composable(Routes.MY_APPS) {
                                    val myAppsVm: MyAppsViewModel = viewModel(
                                        factory = MyAppsViewModel.factory(
                                            app.container.repository,
                                            app.container.installedAppsProvider,
                                            app.container.timeProvider
                                        )
                                    )
                                    MyAppsScreen(viewModel = myAppsVm)
                                }
                                composable(Routes.SECURITY) {
                                    val securityVm: SecurityViewModel = viewModel(
                                        factory = SecurityViewModel.factory(
                                            app.container.repository,
                                            app.container.permissionChecker
                                        )
                                    )
                                    SecurityScreen(viewModel = securityVm)
                                }
                                composable(Routes.MENU) {
                                    MenuScreen(
                                        repository = app.container.repository,
                                        onNavigateToSecurity = { navigateTo(Routes.SECURITY) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
