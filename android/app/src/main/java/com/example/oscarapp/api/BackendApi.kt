package com.example.oscarapp.api

import com.example.oscarapp.model.LoginRequest
import com.example.oscarapp.model.LoginResponse
import com.example.oscarapp.model.VotoRequest
import com.example.oscarapp.model.VotoResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface BackendApi {
    @POST("login")
    suspend fun login(@Body loginRequest: LoginRequest): LoginResponse

    @POST("voto")
    suspend fun votar(@Body votoRequest: VotoRequest): VotoResponse
}