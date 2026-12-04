package com.example.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.oscarapp.R
import com.example.oscarapp.adapter.FilmeAdapter
import com.example.oscarapp.api.ProfessorApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class FilmesActivity : AppCompatActivity() {

    private lateinit var rvFilmes: RecyclerView
    private lateinit var progressBar: ProgressBar
    private var login: String = ""

    private val professorApi: ProfessorApi by lazy {
        Retrofit.Builder()
            .baseUrl("http://200.236.3.97/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProfessorApi::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_filmes)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvFilmes = findViewById(R.id.rvFilmes)
        progressBar = findViewById(R.id.progressBar)
        login = intent.getStringExtra("login") ?: ""

        rvFilmes.layoutManager = LinearLayoutManager(this)
        carregarFilmes()
    }

    private fun mostrarCarregando() {
        progressBar.visibility = View.VISIBLE
    }

    private fun esconderCarregando() {
        progressBar.visibility = View.GONE
    }

    private fun carregarFilmes() {
        mostrarCarregando()

        lifecycleScope.launch {
            try {
                val filmes = withContext(Dispatchers.IO) {
                    professorApi.getFilmes()
                }

                rvFilmes.adapter = FilmeAdapter(filmes) { filme ->
                    val intent = Intent(this@FilmesActivity, DetalheFilmeActivity::class.java)
                    intent.putExtra("login", login)
                    intent.putExtra("filmeId", filme.id)
                    intent.putExtra("filmeNome", filme.nome)
                    intent.putExtra("filmeGenero", filme.genero)
                    intent.putExtra("filmeFoto", filme.foto)
                    startActivity(intent)
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@FilmesActivity,
                    "Erro ao carregar filmes. Verifique sua internet.",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                esconderCarregando()
            }
        }
    }
}