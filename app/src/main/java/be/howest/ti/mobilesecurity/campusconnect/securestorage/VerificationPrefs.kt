package be.howest.ti.mobilesecurity.campusconnect.securestorage

import android.content.Context

object VerificationPrefs {
    private const val PREFS = "auth"
    private const val KEY_VERIFIED = "is_verified"

    fun isVerified(context: Context): Boolean {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_VERIFIED, false)
    }

    fun setVerified(context: Context, verified: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VERIFIED, verified)
            .apply()
    }
}