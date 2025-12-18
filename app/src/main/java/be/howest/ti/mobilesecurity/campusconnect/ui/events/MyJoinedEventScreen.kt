package be.howest.ti.mobilesecurity.campusconnect.ui.events

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.hilt.navigation.compose.hiltViewModel
import be.howest.ti.mobilesecurity.campusconnect.presentation.EventsViewModel
import be.howest.ti.mobilesecurity.campusconnect.ui.components.JoinedEventCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyJoinedEventScreen(
    onBack: () -> Unit,
    viewModel: EventsViewModel = hiltViewModel()
) {
    val myEvents by viewModel.myEvents.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMyEvents()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Joined Events") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // EMPTY STATE
            if (myEvents.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No joined events yet",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Join an event to see it here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            //JOINED EVENTS LIST
            else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(myEvents) { event ->
                        JoinedEventCard(event = event)
                    }
                }
            }
        }
    }
}
