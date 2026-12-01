package com.example.oscarapp.api

import com.example.oscarapp.model.Diretor
import com.example.oscarapp.model.Filme
import retrofit2.http.GET

interface ProfessorApi {
    @GET("filme.json")
    suspend fun getFilmes(): List<Filme>

    @GET("diretor.json")
    suspend fun getDiretores(): List<Diretor>
}