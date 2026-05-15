package com.saniya.weathersnap.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.saniya.weathersnap.ui.camera.CameraScreen
import com.saniya.weathersnap.ui.report.ReportScreen
import com.saniya.weathersnap.ui.saved.SavedReportsScreen
import com.saniya.weathersnap.ui.weather.WeatherScreen
import com.saniya.weathersnap.viewmodel.ReportViewModel

sealed class Screen(val route: String) {
    object Weather : Screen("weather")
    object Report : Screen("report")
    object Camera : Screen("camera")
    object Saved : Screen("saved")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    reportViewModel: ReportViewModel = hiltViewModel()
) {
    NavHost(navController = navController, startDestination = Screen.Weather.route) {
        composable(Screen.Weather.route) {
            WeatherScreen(
                onNavigateToReport = { snapshot ->
                    reportViewModel.setWeather(snapshot)
                    navController.navigate(Screen.Report.route)
                },
                onNavigateToSaved = {
                    navController.navigate(Screen.Saved.route)
                }
            )
        }
        composable(Screen.Report.route) {
            ReportScreen(
                viewModel = reportViewModel,
                onNavigateToCamera = {
                    navController.navigate(Screen.Camera.route)
                },
                onNavigateToSaved = {
                    navController.navigate(Screen.Saved.route) {
                        popUpTo(Screen.Weather.route) { inclusive = false }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Camera.route) {
            CameraScreen(
                onImageCaptured = { path, orig, comp ->
                    reportViewModel.setImage(path, orig, comp)
                    navController.popBackStack()
                },
                onClose = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Saved.route) {
            SavedReportsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
