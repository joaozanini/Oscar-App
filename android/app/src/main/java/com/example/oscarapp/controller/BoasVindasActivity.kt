package com.example.oscarapp.controller

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.oscarapp.R

import android.content.Intent
import android.view.View
import android.widget.TextView

class BoasVindasActivity : AppCompatActivity() {
    private lateinit var tvBoasVindas: TextView
    private lateinit var tvToken: TextView
    private var login: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_boas_vindas)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvBoasVindas = findViewById(R.id.tvBoasVindas)
        tvToken = findViewById(R.id.tvToken)

        val bundle = intent.extras
        if (bundle != null) {
            login = bundle.getString("login").toString()
            val nome = bundle.getString("nome")
            val token = bundle.getInt("token")

            tvBoasVindas.text = "Bem-vindo(a), $nome"
            tvToken.text = "Seu token de votação: $token"
        }
    }

    fun votarFilme(view: View) {
        val intent = Intent(this, FilmesActivity::class.java)
        intent.putExtra("login", login)

        startActivity(intent)
    }

    fun votarDiretor(view: View) {
        val intent = Intent(this, DiretoresActivity::class.java)
        intent.putExtra("login", login)

        startActivity(intent)
    }

    fun confirmarVoto(view: View) {
        val intent = Intent(this, ConfirmarVotoActivity::class.java)
        intent.putExtra("login", login)

        startActivity(intent)
    }

    fun sair(view: View) {
        finish()
    }
}
