package org.example.project

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

// 1. Instancia estándar de SharedPreferences (Clave-Valor Simple)
private val simplePrefs by lazy {
    AndroidContext.context.getSharedPreferences("epn_simple_prefs", Context.MODE_PRIVATE)
}

// 2. Instancia Cifrada de SharedPreferences (Clave-Valor Encriptado por Hardware)
private val encryptedPrefs by lazy {
    val masterKey = MasterKey.Builder(AndroidContext.context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    EncryptedSharedPreferences.create(
        AndroidContext.context,
        "epn_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
}

// Resuelves el guardado según la selección del usuario
actual fun saveSecureData(key: String, value: String, isEncrypted: Boolean) {
    val prefs = if (isEncrypted) encryptedPrefs else simplePrefs
    prefs.edit().putString(key, value).apply()
}

// Resuelves la recuperación. Si no existe, devuelve null de forma segura
actual fun getSecureData(key: String, isEncrypted: Boolean): String? {
    val prefs = if (isEncrypted) encryptedPrefs else simplePrefs
    return prefs.getString(key, null)
}