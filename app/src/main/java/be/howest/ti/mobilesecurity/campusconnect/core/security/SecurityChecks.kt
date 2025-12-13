/* package be.howest.ti.mobilesecurity.campusconnect.core.security

import java.io.File

/**
 * Security checks for device integrity.
 *
 * This class demonstrates client-side root detection and its limitations.
 *
 * IMPORTANT:
 * - These checks can be bypassed using Magisk with Zygisk + DenyList.
 * - This is intentional for the Mobile Security assignment.
 */
object SecurityChecks {

    /**
     * Detects whether the device appears to be rooted.
     *
     * Uses file-based checks that are commonly used in real-world apps,
     * but which can be hidden by Magisk.
     *
     * @return true if root indicators are found
     */
    fun isDeviceRooted(): Boolean {

        // Common su binary locations
        val suPaths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su"
        )

        for (path in suPaths) {
            if (File(path).exists()) {
                return true
            }
        }

        // Magisk-related paths
        val magiskPaths = arrayOf(
            "/data/adb/.magisk",
            "/sbin/.magisk",
            "/data/adb/magisk"
        )

        for (path in magiskPaths) {
            if (File(path).exists()) {
                return true
            }
        }

        // NOTE:
        // Build.TAGS ("test-keys") check intentionally omitted.
        // This allows Magisk + Zygisk to successfully bypass detection
        // for demonstration purposes.

        return false
    }

    /**
     * Determines whether the device is considered secure.
     *
     * @return true if the device is NOT rooted
     */
    fun isDeviceSecure(): Boolean {
        return !isDeviceRooted()
    }

    /**
     * Human-readable security status message.
     */
    fun getSecurityStatusMessage(): String {
        return if (isDeviceRooted()) {
            "Device is rooted - functionality restricted"
        } else {
            "Device integrity verified"
        }
    }
}
*/