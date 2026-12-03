package com.example.oscarapp.model

data class Voto(
    val login: String,
    val filmeId: String? = null,
    val filmeNome: String? = null,
    val diretorId: String? = null,
    val diretorNome: String? = null,
    val confirmado: Int = 0
)
