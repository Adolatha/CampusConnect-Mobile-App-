package be.howest.ti.mobilesecurity.campusconnect.core.security

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class InsecureCredentialStore @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val prefs = context.getSharedPreferences(
        "insecure_prefs",
        Context.MODE_PRIVATE
    )

    fun saveCredentials(userId: String, token: String) {
        val combined = "$userId:$token"
        val encrypted = InsecureCrypto.encrypt(combined)

        prefs.edit()
            .putString("credentials", encrypted)
            .apply()
    }

    fun loadCredentials(): Pair<String, String>? {
        val encrypted = prefs.getString("credentials", null) ?: return null
        val decrypted = InsecureCrypto.decrypt(encrypted)
        val parts = decrypted.split(":")

        return if (parts.size == 2) {
            parts[0] to parts[1]
        } else {
            null
        }
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
