package org.example.project

interface DatabaseRepository {
    fun getAll(): List<MockItem>
    fun insert(item: MockItem)
    fun delete(id: Int)
}

// Declaramos las funciones que cada plataforma (Android) implementará nativamente
expect fun getSqlRepository(): DatabaseRepository
expect fun getNoSqlRepository(): DatabaseRepository