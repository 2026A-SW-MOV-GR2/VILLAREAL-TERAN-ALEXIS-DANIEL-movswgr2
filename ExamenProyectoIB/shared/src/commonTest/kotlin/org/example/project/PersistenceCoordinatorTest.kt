package org.example.project

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// --- SIMULADOR DE BASE DE DATOS LOCAL (FAKE) ---
// Nos permite testear la escritura sin levantar SQLite real ni archivos en Android
class FakeRepository : DatabaseRepository {
    private val memoryDb = mutableListOf<MockItem>()

    override fun getAll(): List<MockItem> = memoryDb
    override fun insert(item: MockItem) { memoryDb.add(item) }
    override fun delete(id: Int) { memoryDb.removeAll { it.id == id } }
}

class PersistenceCoordinatorTest {

    // PRUEBA 1: Validar el correcto cambio del motor de datos
    @Test
    fun testSwitchDataEngine() {
        // 1. Arrange (Configurar el escenario)
        val fakeSql = FakeRepository()
        val fakeNoSql = FakeRepository()
        val coordinator = PersistenceCoordinator(fakeSql, fakeNoSql)

        // 2. Act & Assert 1: Validar que por defecto use la base SQL
        coordinator.useNoSql = false
        assertEquals(fakeSql, coordinator.getCurrentRepository(), "Debería retornar el motor SQL por defecto")

        // 3. Act & Assert 2: Validar que al cambiar el flag conmute a NoSQL
        coordinator.useNoSql = true
        assertEquals(fakeNoSql, coordinator.getCurrentRepository(), "Debería conmutar al motor NoSQL exitosamente")
    }

    // PRUEBA 2: Validar la correcta escritura en el motor activo seleccionado
    @Test
    fun testDataWritingToActiveEngine() {
        // 1. Arrange (Configurar el escenario)
        val fakeSql = FakeRepository()
        val fakeNoSql = FakeRepository()
        val coordinator = PersistenceCoordinator(fakeSql, fakeNoSql)
        val testItem = MockItem(id = 45, emoji = "🧪", title = "Test Unitario", subtitle = "Verificando Capas")

        // 2. Act: Forzar motor SQL y mandar a guardar un registro
        coordinator.useNoSql = false
        coordinator.getCurrentRepository().insert(testItem)

        // 3. Assert (Verificar resultados)
        // El dato debe existir en la lista de SQL
        assertTrue(fakeSql.getAll().contains(testItem), "El registro debió escribirse en la base SQL")
        // La lista de NoSQL debe permanecer totalmente vacía (sin fugas de datos)
        assertTrue(fakeNoSql.getAll().isEmpty(), "La base NoSQL no debió recibir datos mientras SQL estaba activa")
    }
}