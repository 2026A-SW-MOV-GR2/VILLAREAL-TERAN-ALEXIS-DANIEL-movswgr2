package org.example.project

// Contrato multiplataforma para el almacenamiento seguro
expect fun saveSecureData(key: String, value: String, isEncrypted: Boolean)
expect fun getSecureData(key: String, isEncrypted: Boolean): String?