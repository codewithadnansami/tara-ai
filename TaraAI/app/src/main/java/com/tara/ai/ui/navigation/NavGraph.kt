package com.tara.ai.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.tara.ai.ui.components.NeumorphicCard
import com.tara.ai.ui.screens.create.CreateScreen
import com.tara.ai.ui.screens.gallery.GalleryScreen
import com.tara.ai.ui.screens.home.HomeScreen
import com.tara.ai.ui.screens.preview.PreviewScreen
import com.tara.ai.ui.screens.progress.ProgressScreen
import com.tara.ai.ui.screens.projectdetail.ProjectDetailScreen
import com.tara.ai.ui.screens.projects.ProjectsScreen
import com.tara.ai.ui.screens.settings.SettingsScreen
import com.tara.ai.viewmodel.TaraViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Create : Screen("create", "Create", Icons.Default.AddCircle)
    object Projects : Screen("projects", "Projects", Icons.Default.Folder)
    object Gallery : Screen("gallery", "Gallery", Icons.Default.PhotoLibrary)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@Composable
fun TaraNavHost(
    viewModel: TaraViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Home,
        Screen.Create,
        Screen.Projects,
        Screen.Gallery,
        Screen.Settings
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val showBottomNav = items.any { it.route == currentRoute }

            if (showBottomNav) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 8.dp
                ) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.background,
                        tonalElevation = 0.dp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        items.forEach { screen ->
                            val selected = currentRoute == screen.route
                            NavigationBarItem(
                                icon = { Icon(screen.icon, contentDescription = screen.title) },
                                label = { Text(screen.title) },
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                    unselectedTextColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onCreateClick = { navController.navigate(Screen.Create.route) },
                    onJobClick = { jobId -> navController.navigate("progress/$jobId") },
                    onProjectClick = { jobId -> navController.navigate("projectDetail/$jobId") }
                )
            }
            composable(Screen.Create.route) {
                CreateScreen(
                    viewModel = viewModel,
                    onJobStarted = { jobId ->
                        navController.navigate("progress/$jobId") {
                            popUpTo(Screen.Create.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Projects.route) {
                ProjectsScreen(
                    viewModel = viewModel,
                    onProjectClick = { jobId -> navController.navigate("projectDetail/$jobId") }
                )
            }
            composable(Screen.Gallery.route) {
                GalleryScreen(
                    viewModel = viewModel,
                    onImageClick = { imageId -> navController.navigate("preview/$imageId") }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = viewModel)
            }
            composable(
                route = "progress/{jobId}",
                arguments = listOf(navArgument("jobId") { type = NavType.StringType })
            ) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
                ProgressScreen(
                    viewModel = viewModel,
                    jobId = jobId,
                    onViewResults = { jId -> navController.navigate("projectDetail/$jId") },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "preview/{imageId}",
                arguments = listOf(navArgument("imageId") { type = NavType.StringType })
            ) { backStackEntry ->
                val imageId = backStackEntry.arguments?.getString("imageId") ?: ""
                PreviewScreen(
                    viewModel = viewModel,
                    imageId = imageId,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "projectDetail/{jobId}",
                arguments = listOf(navArgument("jobId") { type = NavType.StringType })
            ) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
                ProjectDetailScreen(
                    viewModel = viewModel,
                    jobId = jobId,
                    onImageClick = { imageId -> navController.navigate("preview/$imageId") },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
