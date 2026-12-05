package com.example.oscarapp.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitConfig {
    // Endereço do nosso backend: 10.0.2.2 é o computador visto pelo emulador.
    // No celular, trocar pelo IP do computador na mesma rede Wi-Fi.
    const val BACKEND_URL = "http://10.0.2.2:3000/"

    // Servidor do professor, de onde vêm filme.json e diretor.json
    const val PROFESSOR_URL = "http://200.236.3.97/"

    val backendApi: BackendApi by lazy {
        Retrofit.Builder()
            .baseUrl(BACKEND_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BackendApi::class.java)
    }

    val professorApi: ProfessorApi by lazy {
        Retrofit.Builder()
            .baseUrl(PROFESSOR_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProfessorApi::class.java)
    }
}
