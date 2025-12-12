package be.howest.ti.mobilesecurity.campusconnect.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import be.howest.ti.mobilesecurity.campusconnect.ui.auth.LoginScreen
import be.howest.ti.mobilesecurity.campusconnect.ui.events.EventsScreen
import be.howest.ti.mobilesecurity.campusconnect.ui.events.EventDetailScreen

/**
 * Main navigation host for the CampusConnect app
 * Connects all screens with proper navigation flow
 */
@Composable
fun CampusConnectNavHost(
    navController: NavHostController = rememberNavController()
) {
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
                onOpenAdmin = {
                    navController.navigate(Screen.HiddenAdmin.route)
                }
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

//        // My Events Screen
//        composable(Screen.MyEvents.route) {
//            MyEventsScreen(
//                onBack = { navController.popBackStack() }
//            )
//        }

//        // Settings Screen
//        composable(Screen.Settings.route) {
//            SettingsScreen(
//                onBack = { navController.popBackStack() },
//                onLogout = {
//                    navController.navigate(Screen.Login.route) {
//                        popUpTo(0) { inclusive = true }
//                    }
//                }
//            )
//        }

//        // Help Screen
//        composable(Screen.Help.route) {
//            HelpScreen(
//                onNavigateBack = { navController.popBackStack() }
//            )
//        }

        // Hidden Admin Screen (secret)
        // Hidden Admin Screen (secret)
        composable(Screen.HiddenAdmin.route) {
            be.howest.ti.mobilesecurity.campusconnect.ui.screens.HiddenAdminScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

    }
}

