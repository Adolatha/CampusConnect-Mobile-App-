package be.howest.ti.mobilesecurity.campusconnect.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import be.howest.ti.mobilesecurity.campusconnect.presentation.EventsViewModel
import be.howest.ti.mobilesecurity.campusconnect.presentation.SettingsViewModel
import be.howest.ti.mobilesecurity.campusconnect.ui.auth.LoginScreen
import be.howest.ti.mobilesecurity.campusconnect.ui.events.EventsScreen
import be.howest.ti.mobilesecurity.campusconnect.ui.events.EventDetailScreen
import be.howest.ti.mobilesecurity.campusconnect.ui.events.MyJoinedEventScreen
import be.howest.ti.mobilesecurity.campusconnect.ui.screens.SettingsAdminEntryScreen

/**
 * Main navigation host for the CampusConnect app
 * Connects all screens with proper navigation flow
 */
@Composable
fun CampusConnectNavHost(
    navController: NavHostController = rememberNavController()
) {
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        // Login Screen
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Events.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }


        // Events List Screen
        composable(Screen.Events.route) {
            EventsScreen(
                onEventClick = { eventId ->
                    navController.navigate(Screen.EventDetail.createRoute(eventId))
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                },

            )
        }
        // Event Detail Screen
        composable(
            route = Screen.EventDetail.route,
            arguments = listOf(
                androidx.navigation.navArgument("eventId") {
                    type = androidx.navigation.NavType.IntType
                }
            )
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getInt("eventId") ?: 0
            EventDetailScreen(
                eventId = eventId,
                onBack = { navController.popBackStack() }
            )
        }

       // My Events Screen
       composable(Screen.MyEvents.route) {
            val viewModel: EventsViewModel = hiltViewModel()
            viewModel.loadMyEvents()

            MyJoinedEventScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            SettingsAdminEntryScreen(
                onNavigateBack = { navController.popBackStack() },
                onOpenAdmin = {
                    navController.navigate(Screen.HiddenAdmin.route)
                },
                onOpenMyEvents = {
                    navController.navigate(Screen.MyEvents.route)
                },
                onLogout = {
                    settingsViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                }
            )
        }
       composable(Screen.HiddenAdmin.route) {
            be.howest.ti.mobilesecurity.campusconnect.ui.screens.HiddenAdminScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

    }
}

