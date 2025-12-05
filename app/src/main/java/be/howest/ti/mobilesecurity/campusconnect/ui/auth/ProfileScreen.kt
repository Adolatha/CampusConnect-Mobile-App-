//
//package be.howest.ti.mobilesecurity.campusconnect.ui.profile
//
//import android.content.Context
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.Button
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.OutlinedTextFieldDefaults
//import androidx.compose.material3.Text
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.security.crypto.EncryptedSharedPreferences
//import androidx.security.crypto.MasterKeys
//import java.io.IOException
//import java.security.GeneralSecurityException
//
//
//
//
//@Composable
//fun ProfileScreen() {
//    var privateNote by remember { mutableStateOf("") }
//    var loadedNote by remember { mutableStateOf("") }
//    var message by remember { mutableStateOf("") }
//    val context = LocalContext.current
//
//    val secureStorage = remember { SecureStorage(context) }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(24.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        Text(
//            "My Secure Note",
//            style = MaterialTheme.typography.headlineLarge.copy(
//                fontWeight = FontWeight.Bold,
//                color = MaterialTheme.colorScheme.primary
//            )
//        )
//        Spacer(modifier = Modifier.height(16.dp))
//        Text("This note is saved using strong encryption.")
//        Spacer(modifier = Modifier.height(32.dp))
//
//        OutlinedTextField(
//            value = privateNote,
//            onValueChange = { privateNote = it },
//            label = { Text("Type your secret note...") },
//            modifier = Modifier.fillMaxWidth(),
//            colors = OutlinedTextFieldDefaults.colors(
//                focusedBorderColor = MaterialTheme.colorScheme.primary,
//                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
//            )
//        )
//        Spacer(modifier = Modifier.height(16.dp))
//
//        Button(
//            onClick = {
//                if (secureStorage.saveSecretNote(privateNote)) {
//                    message = "Note saved securely!"
//                    privateNote = ""
//                } else {
//                    message = "Error: Could not save note."
//                }
//            },
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Text("Save Securely")
//        }
//        Spacer(modifier = Modifier.height(8.dp))
//
//
//        Button(
//            onClick = {
//                val note = secureStorage.loadSecretNote()
//                if (note != null && note.isNotEmpty()) {
//                    loadedNote = "Your secret: $note"
//                    message = "Note loaded!"
//                } else {
//                    loadedNote = ""
//                    message = "No secret note found."
//                }
//            },
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Text("Load Securely")
//        }
//
//        Spacer(modifier = Modifier.height(24.dp))
//        Text(message, color = MaterialTheme.colorScheme.primary)
//        Text(loadedNote, style = MaterialTheme.typography.bodyLarge)
//    }
//}
//
//
//private class SecureStorage(context: Context) {
//
//    private val masterKeyAlias = try {
//        MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
//    } catch (e: GeneralSecurityException) {
//        e.printStackTrace()
//        null
//    } catch (e: IOException) {
//        e.printStackTrace()
//        null
//    }
//
//    private val sharedPreferences = if (masterKeyAlias != null) {
//        try {
//            EncryptedSharedPreferences.create(
//                "secret_profile_file",
//                masterKeyAlias,
//                context,
//                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
//                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
//            )
//        } catch (e: GeneralSecurityException) {
//            e.printStackTrace()
//            null
//        } catch (e: IOException) {
//            e.printStackTrace()
//            null
//        }
//    } else {
//        null
//    }
//
//    fun saveSecretNote(note: String): Boolean {
//        return if (sharedPreferences != null) {
//            sharedPreferences.edit().putString("MY_SECRET_NOTE", note).commit()
//            true
//        } else {
//            false
//        }
//    }
//
//    fun loadSecretNote(): String? {
//        return sharedPreferences?.getString("MY_SECRET_NOTE", null)
//    }
//}