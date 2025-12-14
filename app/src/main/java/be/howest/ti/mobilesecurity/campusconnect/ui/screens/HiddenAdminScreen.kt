package be.howest.ti.mobilesecurity.campusconnect.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import be.howest.ti.mobilesecurity.campusconnect.presentation.AdminUiState
import be.howest.ti.mobilesecurity.campusconnect.presentation.HiddenAdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
/**
 * Hidden admin screen - demonstrates security through obscurity vulnerability
 * This screen is not accessible through normal navigation
 *
 * SECURITY VULNERABILITIES:
 * - Hardcoded admin password (easily found via reverse engineering)
 * - Security through obscurity (hidden route is not secure)
 * - No proper authentication/authorization
 * - Exposed secret keys in client code
 *
 * This demonstrates IDOR and improper access control vulnerabilities
 */
@Composable
fun HiddenAdminScreen(
    onNavigateBack: () -> Unit,
    viewModel: HiddenAdminViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var password by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Panel") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    titleContentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            )

        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Warning banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Restricted Area - Admin Access Only",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            when (val state = uiState) {
                is AdminUiState.Locked -> {
                    AdminLoginForm(
                        password = password,
                        onPasswordChange = { password = it },
                        onUnlock = { viewModel.unlock(password) }
                    )
                }
                is AdminUiState.Unlocked -> {
                    AdminPanel(
                        secretKey = state.secretKey,
                        adminData = state.adminData,
                        onLock = { viewModel.lock() }
                    )
                }
                is AdminUiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AdminLoginForm(
                        password = password,
                        onPasswordChange = { password = it },
                        onUnlock = { viewModel.unlock(password) }
                    )
                }
            }

            HorizontalDivider()

            // Vulnerability information
//            Card(
//                modifier = Modifier.fillMaxWidth(),
//                colors = CardDefaults.cardColors(
//                    containerColor = MaterialTheme.colorScheme.surfaceVariant
//                )
//            ) {
//                Column(
//                    modifier = Modifier.padding(16.dp),
//                    verticalArrangement = Arrangement.spacedBy(8.dp)
//                ) {
//                    Text(
//                        text = "🔓 Security Vulnerabilities in this Screen",
//                        style = MaterialTheme.typography.titleMedium,
//                        color = MaterialTheme.colorScheme.error
//                    )
//                    Text(
//                        text = """
//                            1. Hardcoded admin password in source code
//                            2. Secret keys stored in client application
//                            3. Security through obscurity (hidden URL)
//                            4. No server-side validation
//                            5. IDOR vulnerability - anyone with the route can access
//
//                            Hint: Try decompiling the APK to find the password!
//                        """.trimIndent(),
//                        style = MaterialTheme.typography.bodySmall,
//                        color = MaterialTheme.colorScheme.onSurfaceVariant
//                    )
//                }
//            }
        }
    }
}

@Composable
private fun AdminLoginForm(
    password: String,
    onPasswordChange: (String) -> Unit,
    onUnlock: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.CenterHorizontally),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Enter Admin Password",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true
            )

            Button(
                onClick = onUnlock,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Unlock")
            }
        }
    }
}

@Composable
private fun AdminPanel(
    secretKey: String,
    adminData: String,
    onLock: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Admin Access Granted",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            HorizontalDivider()

            Text(
                text = "Secret API Key:",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = secretKey,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(8.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            HorizontalDivider()

            Text(
                text = "Admin Data:",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Text(
                text = adminData,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onLock,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lock Admin Panel")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HiddenAdminScreenPreview() {
    MaterialTheme {
        HiddenAdminScreen(onNavigateBack = {})
    }
}

