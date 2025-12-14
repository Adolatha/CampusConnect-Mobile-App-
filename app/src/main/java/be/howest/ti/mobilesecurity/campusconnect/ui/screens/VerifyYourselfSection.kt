package be.howest.ti.mobilesecurity.campusconnect.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import be.howest.ti.mobilesecurity.campusconnect.securestorage.SecureIdStore
import be.howest.ti.mobilesecurity.campusconnect.securestorage.VerificationPrefs

@Composable
fun VerifyYourselfSection() {
    val context = LocalContext.current

    var verified by remember { mutableStateOf(VerificationPrefs.isVerified(context)) }

    // Photo Picker launcher (Android recommended) :contentReference[oaicite:8]{index=8}
    val pickIdLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.readBytes()
            if (bytes != null) {
                SecureIdStore.saveEncryptedIdImage(context, bytes)
                VerificationPrefs.setVerified(context, true)
                verified = true
            }
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Verify yourself", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Upload your ID for verification.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(if (verified) "✅" else "")
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!verified) {
                Button(
                    onClick = {
                        pickIdLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Text("Upload student ID")
                }
            } else {
                OutlinedButton(
                    onClick = {
                        SecureIdStore.deleteEncryptedIdImage(context)
                        VerificationPrefs.setVerified(context, false)
                        verified = false
                    }
                ) {
                    Text("Reset verification")
                }
            }
        }
    }
}