package com.example.pocketpal.penyimpanan

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class ManajerEnkripsi {

    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private fun ambilKunci(): SecretKey {
        val ada = (keyStore.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey
        if (ada != null) return ada
        val pembuat = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        pembuat.init(
            KeyGenParameterSpec.Builder(
                ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return pembuat.generateKey()
    }

    fun enkripsi(teks: String): String {
        val cipher = Cipher.getInstance(TRANSFORMASI)
        cipher.init(Cipher.ENCRYPT_MODE, ambilKunci())
        val hasil = cipher.doFinal(teks.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(cipher.iv + hasil, Base64.NO_WRAP)
    }

    fun dekripsi(data: String): String? = try {
        val semua = Base64.decode(data, Base64.NO_WRAP)
        val iv = semua.copyOfRange(0, UKURAN_IV)
        val cipher = Cipher.getInstance(TRANSFORMASI)
        cipher.init(Cipher.DECRYPT_MODE, ambilKunci(), GCMParameterSpec(128, iv))
        String(cipher.doFinal(semua, UKURAN_IV, semua.size - UKURAN_IV), Charsets.UTF_8)
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val ALIAS = "pocketpal_kunci_token"
        const val TRANSFORMASI = "AES/GCM/NoPadding"
        const val UKURAN_IV = 12
    }
}