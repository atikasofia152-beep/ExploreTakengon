package com.example.exploretakengon.data.model

data class User(
    val id: Long = 0,
    val username: String,
    val email: String,
    val role: String // "ADMIN" or "USER"
)
