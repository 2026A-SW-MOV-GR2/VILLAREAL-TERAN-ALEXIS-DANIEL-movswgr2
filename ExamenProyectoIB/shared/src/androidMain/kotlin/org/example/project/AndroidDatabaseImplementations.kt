package org.example.project

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File

// --- CONTEXTO GLOBAL PARA ANDROID ---
// Objeto helper para capturar el contexto de Android sin romper KMP
object AndroidContext {
    lateinit var context: Context
}

// ==========================================
// 1. IMPLEMENTACIÓN RELACIONAL: SQLite Nativo
// ==========================================
class SqlAndroidRepository(context: Context) : DatabaseRepository, SQLiteOpenHelper(context, "epn_sql.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE items (id INTEGER PRIMARY KEY, emoji TEXT, title TEXT, subtitle TEXT)")
        // Datos iniciales de prueba para el paradigma SQL
        db.execSQL("INSERT INTO items VALUES (1, '📁', 'Base SQL 1', 'Dato guardado en SQLite')")
        db.execSQL("INSERT INTO items VALUES (2, '📊', 'Base SQL 2', 'Estructura relacional estricta')")
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {}

    override fun getAll(): List<MockItem> {
        val list = mutableListOf<MockItem>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM items", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(MockItem(
                    id = cursor.getInt(0),
                    emoji = cursor.getString(1),
                    title = cursor.getString(2),
                    subtitle = cursor.getString(3)
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    override fun insert(item: MockItem) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("id", item.id)
            put("emoji", item.emoji)
            put("title", item.title)
            put("subtitle", item.subtitle)
        }
        db.insertWithOnConflict("items", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun delete(id: Int) {
        val db = this.writableDatabase
        db.delete("items", "id = ?", arrayOf(id.toString()))
    }
}

// ==========================================
// 2. IMPLEMENTACIÓN NO RELACIONAL: Documentos JSON
// ==========================================
// Simulamos una base de datos NoSQL documental nativa escribiendo archivos de texto plano serializados
class NoSqlAndroidRepository(context: Context) : DatabaseRepository {
    private val file = File(context.filesDir, "epn_nosql.json")

    init {
        if (!file.exists()) {
            // Inicializamos la base de datos NoSQL con registros en formato JSON libre
            file.writeText("""
                [
                    {"id": 101, "emoji": "🍃", "title": "Documento NoSQL A", "subtitle": "Esquema dinámico en JSON"},
                    {"id": 102, "emoji": "⚡", "title": "Documento NoSQL B", "subtitle": "Colección orientada a objetos"}
                ]
            """.trimIndent())
        }
    }

    private fun readFromFile(): MutableList<MockItem> {
        // Al ser un mockup NoSQL local nativo, leemos la colección completa
        val text = file.readText()
        if (text.isEmpty()) return mutableListOf()
        // Parseo manual rápido para evitar conflictos de dependencias externas en Android nativo
        val items = mutableListOf<MockItem>()
        val regex = """\{"id":\s*(\d+),\s*"emoji":\s*"([^"]+)",\s*"title":\s*"([^"]+)",\s*"subtitle":\s*"([^"]+)"\}""".toRegex()
        regex.findAll(text).forEach { match ->
            items.add(MockItem(
                id = match.groupValues[1].toInt(),
                emoji = match.groupValues[2],
                title = match.groupValues[3],
                subtitle = match.groupValues[4]
            ))
        }
        return items
    }

    private fun saveToFile(list: List<MockItem>) {
        val json = list.joinToString(prefix = "[\n", postfix = "\n]", separator = ",\n") {
            """{"id": ${it.id}, "emoji": "${it.emoji}", "title": "${it.title}", "subtitle": "${it.subtitle}"}"""
        }
        file.writeText(json)
    }

    override fun getAll(): List<MockItem> = readFromFile()

    override fun insert(item: MockItem) {
        val currentList = readFromFile()
        currentList.removeAll { it.id == item.id }
        currentList.add(item)
        saveToFile(currentList)
    }

    override fun delete(id: Int) {
        val currentList = readFromFile()
        currentList.removeAll { it.id == id }
        saveToFile(currentList)
    }
}

// ==========================================
// 3. RESOLUCIÓN DE LOS INYECTORES ACTUAL
// ==========================================
actual fun getSqlRepository(): DatabaseRepository = SqlAndroidRepository(AndroidContext.context)
actual fun getNoSqlRepository(): DatabaseRepository = NoSqlAndroidRepository(AndroidContext.context)