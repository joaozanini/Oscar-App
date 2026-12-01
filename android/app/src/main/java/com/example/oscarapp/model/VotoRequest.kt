package com.example.oscarapp.model

data class VotoRequest(
    val login: String,
    val token: Int,
    val filmeId: String,
    val diretorId: String
)