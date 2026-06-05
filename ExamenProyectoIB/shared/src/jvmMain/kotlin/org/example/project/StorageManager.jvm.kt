package org.example.project

// Un mapa en memoria simple solo para que compile la versión de Desktop
private val jvmMockStorage = mutableMapOf<String, String>()

actual fun saveSecureData(key: String, value: String, isEncrypted: Boolean) {
    jvmMockStorage[key] = value
}

actual fun getSecureData(key: String, isEncrypted: Boolean): String? {
    return jvmMockStorage[key]
}

// 1. Creamos una clase de repositorio vacía solo para que la JVM cumpla la interfaz
class JvmFakeRepository : DatabaseRepository {
    override fun getAll(): List<MockItem> = emptyList()
    override fun insert(item: MockItem) {}
    override fun delete(id: Int) {}
}

// 2. Firmamos el contrato 'actual' para que la compilación de JVM no falle
actual fun getSqlRepository(): DatabaseRepository = JvmFakeRepository()
actual fun getNoSqlRepository(): DatabaseRepository = JvmFakeRepository()