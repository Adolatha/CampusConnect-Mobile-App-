package be.howest.ti.mobilesecurity.campusconnect.securestorage

import android.content.Context
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import java.io.File

object SecureIdStore {
    private const val DIR_NAME = "verification"
    private const val FILE_NAME = "student_id.enc"

    private fun dir(context: Context): File {
        val d = File(context.filesDir, DIR_NAME)   // internal app storage :contentReference[oaicite:6]{index=6}
        if (!d.exists()) d.mkdirs()
        return d
    }

    private fun masterKey(context: Context): MasterKey {
        return MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    fun saveEncryptedIdImage(context: Context, bytes: ByteArray) {
        val outFile = File(dir(context), FILE_NAME)

        val encryptedFile = EncryptedFile.Builder(
            context,
            outFile,
            masterKey(context),
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()

        encryptedFile.openFileOutput().use { it.write(bytes) }
    }

    fun hasEncryptedIdImage(context: Context): Boolean {
        return File(dir(context), FILE_NAME).exists()
    }

    fun deleteEncryptedIdImage(context: Context) {
        File(dir(context), FILE_NAME).delete()
    }
}