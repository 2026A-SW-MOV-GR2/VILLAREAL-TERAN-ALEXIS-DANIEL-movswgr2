package org.example.project

class PersistenceCoordinator(
    private val sqlRepository: DatabaseRepository,
    private val noSqlRepository: DatabaseRepository
) {
    // Flag lógico para alternar los motores
    var useNoSql: Boolean = false

    // Retorna la capa de datos activa según el estado del flag
    fun getCurrentRepository(): DatabaseRepository {
        return if (useNoSql) noSqlRepository else sqlRepository
    }
}