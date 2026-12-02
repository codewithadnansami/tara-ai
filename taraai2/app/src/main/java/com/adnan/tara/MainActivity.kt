package com.adnan.tara

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.adnan.tara.ui.assets.AssetLibraryScreen
import com.adnan.tara.ui.autopilot.AutoPilotScreen
import com.adnan.tara.ui.components.BottomNavBar
import com.adnan.tara.ui.courses.CourseLibraryScreen
import com.adnan.tara.ui.dashboard.DashboardScreen
import com.adnan.tara.ui.editor.PosterEditorScreen
import com.adnan.tara.ui.gallery.PosterGalleryScreen
import com.adnan.tara.ui.generator.PosterGeneratorScreen
import com.adnan.tara.ui.scanner.WebsiteScannerScreen
import com.adnan.tara.ui.settings.SettingsScreen
import com.adnan.tara.ui.theme.TaraTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as TaraApplication
        val repository = app.repository

        setContent {
            TaraTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"

                val showBottomBar = !currentRoute.startsWith("editor")

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            BottomNavBar(
                                currentRoute = currentRoute,
                                onNavigate = { route ->
                                    navController.navigate(route) {
                                        popUpTo("dashboard") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("dashboard") {
                            DashboardScreen(
                                repository = repository,
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }
                        composable("scanner") {
                            WebsiteScannerScreen(
                                repository = repository,
                                onNavigateToCourses = { navController.navigate("courses") }
                            )
                        }
                        composable("courses") {
                            CourseLibraryScreen(
                                repository = repository,
                                onGeneratePosters = { courseId ->
                                    navController.navigate("generator_with_id/$courseId")
                                }
                            )
                        }
                        composable("generator") {
                            PosterGeneratorScreen(
                                repository = repository,
                                onEditPoster = { posterId -> navController.navigate("editor/$posterId") }
                            )
                        }
                        composable(
                            route = "generator_with_id/{courseId}",
                            arguments = listOf(navArgument("courseId") { type = NavType.LongType })
                        ) { backStack ->
                            val courseId = backStack.arguments?.getLong("courseId")
                            PosterGeneratorScreen(
                                repository = repository,
                                preselectedCourseId = courseId,
                                onEditPoster = { posterId -> navController.navigate("editor/$posterId") }
                            )
                        }
                        composable(
                            route = "editor/{posterId}",
                            arguments = listOf(navArgument("posterId") { type = NavType.LongType })
                        ) { backStack ->
                            val posterId = backStack.arguments?.getLong("posterId") ?: 0L
                            PosterEditorScreen(
                                posterId = posterId,
                                repository = repository,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("gallery") {
                            PosterGalleryScreen(
                                repository = repository,
                                onEditPoster = { posterId -> navController.navigate("editor/$posterId") }
                            )
                        }
                        composable("assets") {
                            AssetLibraryScreen(repository = repository)
                        }
                        composable("autopilot") {
                            AutoPilotScreen(repository = repository)
                        }
                        composable("settings") {
                            SettingsScreen(repository = repository)
                        }
                    }
                }
            }
        }
    }
}
