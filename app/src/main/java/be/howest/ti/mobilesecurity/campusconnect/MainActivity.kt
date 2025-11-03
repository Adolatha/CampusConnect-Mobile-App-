// File: .../campusconnect/MainActivity.kt
package be.howest.ti.mobilesecurity.campusconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import be.howest.ti.mobilesecurity.campusconnect.ui.auth.LoginScreen // Import YOUR screen
import be.howest.ti.mobilesecurity.campusconnect.ui.theme.CampusConnectTheme // Import your theme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint // Keep this line
class MainActivity : ComponentActivity() {

    // Delete the old @Inject database code and the onCreate code

    // Add this new onCreate function
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // This loads your project's theme (colors, fonts)
            CampusConnectTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {

                    // This code will set up simple navigation
                    var loggedIn by remember { mutableStateOf(false) }

                    if (loggedIn) {
                        // This is where your friend's EventListScreen will go
                        MainAppScreenPlaceholder()
                    } else {
                        // Show YOUR LoginScreen
                        LoginScreen(onLoginSuccess = { loggedIn = true })
                    }
                }
            }
        }
    }
}

// A temporary placeholder for your friend's screen
@Composable
fun MainAppScreenPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("You are logged in! (Event Screen will go here)")
    }
}