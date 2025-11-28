package be.howest.ti.mobilesecurity.campusconnect.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Events : Screen("events")
    object EventDetail : Screen("event_detail/{eventId}") {
        fun createRoute(eventId: Int) = "event_detail/$eventId"
    }
    object MyEvents : Screen("my_events")
    object Settings : Screen("settings")
    object Help : Screen("help")

    /**
     * Hidden admin screen - not accessible through normal navigation
     * This screen is intentionally hidden and requires special access
     * Demonstrates security through obscurity (which is NOT secure!)
     */
    object HiddenAdmin : Screen("hidden_admin_panel_secret_access")
}

