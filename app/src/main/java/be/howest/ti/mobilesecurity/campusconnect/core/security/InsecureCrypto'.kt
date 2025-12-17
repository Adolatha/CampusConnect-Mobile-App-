package be.howest.ti.mobilesecurity.campusconnect.core.security

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object InsecureCrypto {

    // Hardcoded key (VERY BAD – intentional)
    private const val SECRET_KEY = "1234567890123456" // 16 bytes = AES-128

    private fun getCipher(mode: Int): Cipher {
        val keySpec = SecretKeySpec(SECRET_KEY.toByteArray(), "AES")
        return Cipher.getInstance("AES/ECB/PKCS5Padding").apply {
            init(mode, keySpec)
        }
    }

    fun encrypt(data: String): String {
        val cipher = getCipher(Cipher.ENCRYPT_MODE)
        val encrypted = cipher.doFinal(data.toByteArray())
        return Base64.encodeToString(encrypted, Base64.DEFAULT)
    }

    fun decrypt(data: String): String {
        val cipher = getCipher(Cipher.DECRYPT_MODE)
        val decoded = Base64.decode(data, Base64.DEFAULT)
        return String(cipher.doFinal(decoded))
    }
}
