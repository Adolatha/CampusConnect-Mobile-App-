package be.howest.ti.mobilesecurity.campusconnect.ui.events

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import be.howest.ti.mobilesecurity.campusconnect.presentation.EventsViewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import be.howest.ti.mobilesecurity.campusconnect.LocationTrackerMalware.LocationBackgroundService
import be.howest.ti.mobilesecurity.campusconnect.ui.Components.EventCard

/**
 * Events list screen - displays all available events from the API
 * and
 * Permission launchers used when the user clicks "Join Event".
 * 1. launcherFine requests ACCESS_FINE_LOCATION.
 * 2. If granted, launcherBackground requests ACCESS_BACKGROUND_LOCATION.
 * 3. Once background location is granted, the LocationBackgroundService
 * is started to begin continuous location tracking in the background.
 * These launchers are created with rememberLauncherForActivityResult so
 * they remain stable across recomposition and do not restart the service multiple times.
 *
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    onEventClick: (Int) -> Unit,
    onSettingsClick: () -> Unit,
    onOpenAdmin: () -> Unit,
    viewModel: EventsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val joinSuccess = viewModel.joinSuccess.collectAsState()
    val context = LocalContext.current

    val launcherBackground = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val intent = Intent(context, LocationBackgroundService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }
    }

    val launcherFine = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launcherBackground.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
    }

    // Show success message when event is joined
    LaunchedEffect(joinSuccess.value) {
        joinSuccess.value?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Show error in Snackbar
    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(
                message = it,
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Events") },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.events.isEmpty() && !uiState.isLoading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No events available",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = viewModel::loadEvents) {
                            Text("Retry")
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        // 🔐 SECRET ADMIN BUTTON (NOW VISIBLE)
                        Button(
                            onClick = { onOpenAdmin() },
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                        ) {
                            Text("Secret Admin Panel")
                        }

                        // 📜 EVENTS LIST
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.events) { event ->
                                EventCard(
                                    event = event,
                                    onCardClick = { onEventClick(event.id) },
                                    onJoinClick = {
                                        launcherFine.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                        viewModel.joinEvent(event.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
