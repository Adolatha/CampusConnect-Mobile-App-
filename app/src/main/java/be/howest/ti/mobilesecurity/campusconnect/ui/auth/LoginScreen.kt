// File: .../ui/auth/LoginScreen.kt
package be.howest.ti.mobilesecurity.campusconnect.ui.auth

// Make sure you have all these imports
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults // <-- NEW/CORRECT IMPORT
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import be.howest.ti.mobilesecurity.campusconnect.R
import be.howest.ti.mobilesecurity.campusconnect.core.RootDetector

/**
 * Your Login Screen with enhanced UI. (And bug fixes!)
 */
@OptIn(ExperimentalMaterial3Api::class) // Still needed for OutlinedTextField
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isRooted by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (RootDetector.isDeviceRooted()) {
            isRooted = true
            message = "ROOT DETECTED: App functionality is disabled."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.loginicon),
            contentDescription = "App Logo",
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(20.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "Campus Connect",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        )
        Spacer(modifier = Modifier.height(32.dp))

        // --- Username TextField ---
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            enabled = !isRooted,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            // --- THIS IS THE FIX ---
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )
        Spacer(modifier = Modifier.height(16.dp))

        // --- Password TextField ---
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            enabled = !isRooted,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            // --- THIS IS THE FIX ---
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )
        Spacer(modifier = Modifier.height(32.dp))

        // --- Login Button ---
        Button(
            onClick = {
                if (checkCredentials(username, password)) {
                    onLoginSuccess()
                } else {
                    message = "Invalid username or password"
                }
            },
            enabled = !isRooted,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Login", style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onPrimary))
        }
        Spacer(modifier = Modifier.height(16.dp))




        Spacer(modifier = Modifier.height(24.dp))
        Text(
            message,
            color = if (isRooted) Color.Red else MaterialTheme.colorScheme.error,
            fontWeight = if (isRooted) FontWeight.Bold else null
        )
    }
}

/**
 * VULNERABILITY #1: Hardcoded Credentials (for Frida bypass)
 */
private fun checkCredentials(user: String, pass: String): Boolean {
    val validUser = "admin"
    val validPass = "password123"
    return user == validUser && pass == validPass
}

/**
 * VULNERABILITY #2: Unsafe Credential Storage
 */
private fun saveCredentialsUnsafely(context: Context, user: String, pass: String) {
    val prefs = context.getSharedPreferences("UserData", Context.MODE_PRIVATE)
    with(prefs.edit()) {
        putString("USERNAME", user)
        putString("PASSWORD", pass)
        apply()
    }
}