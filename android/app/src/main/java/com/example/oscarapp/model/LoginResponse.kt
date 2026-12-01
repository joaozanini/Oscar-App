package com.example.oscarapp.model

data class LoginResponse(
    val nome: String,
    val token: Int,
    val jaVotou: Boolean,
    val filmeId: String?,
    val diretorId: String?
)