package org.example.project

import kotlinx.serialization.Serializable

@Serializable
data class Post(
    val id: Int? = null,
    val userId: Int? = null,
    var title: String,
    var body: String
)