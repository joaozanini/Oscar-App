package com.example.oscarapp.controller

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.oscarapp.R

import android.content.Intent
import android.view.View

class BoasVindasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_boas_vindas)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun votarFilme(view: View) {
        val intent = Intent(this, FilmesActivity::class.java)

        startActivity(intent)
    }

    fun votarDiretor(view: View) {
        val intent = Intent(this, DiretoresActivity::class.java)

        startActivity(intent)
    }

    fun confirmarVoto(view: View) {
        val intent = Intent(this, ConfirmarVotoActivity::class.java)

        startActivity(intent)
    }

    fun sair(view: View) {
        finish()
    }
}