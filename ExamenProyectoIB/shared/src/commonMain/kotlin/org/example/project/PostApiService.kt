package org.example.project

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class PostApiService {
    // Configuramos el cliente Ktor con el motor de JSON
    val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true // Si la API manda campos extra, los ignora sin romperse
            })
        }
    }

    // 1. PETICIÓN GET: Cambiado 'async' por 'suspend'
    suspend fun getPost(id: Int): Post {
        return client.get("https://jsonplaceholder.typicode.com/posts/$id").body()
    }

    // 2. PETICIÓN PUT: Cambiado 'async' por 'suspend'
    suspend fun updatePost(id: Int, post: Post): Post {
        return client.put("https://jsonplaceholder.typicode.com/posts/$id") {
            contentType(ContentType.Application.Json)
            setBody(post)
        }.body()
    }
}