@file:OptIn(ExperimentalMaterial3Api::class)

package be.howest.ti.mobilesecurity.campusconnect.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import be.howest.ti.mobilesecurity.campusconnect.presentation.SettingsUiState
import be.howest.ti.mobilesecurity.campusconnect.presentation.SettingsViewModel
import be.howest.ti.mobilesecurity.campusconnect.ui.components.ConfirmDialog
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.platform.LocalContext


/**
 * Settings screen with user info and logout option
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAdminEntryScreen(
    onNavigateBack: () -> Unit,
    onOpenAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
    val userId = prefs.getInt("auth_userId", -1)
    val userName = prefs.getString("auth_username", "Unknown User") ?: "Unknown User"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Account",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "$userName (ID: $userId)",
                style = MaterialTheme.typography.titleMedium
            )
            VerifyYourselfSection()

            Divider()

            TextButton(onClick = onOpenAdmin) {
                Text(
                    text = "Admin Panel",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Logout
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Logout")
            }
        }
    }
}
