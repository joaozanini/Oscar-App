package com.example.oscarapp.controller

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.oscarapp.R
import com.example.oscarapp.data.dao.VotoDAO
import com.example.oscarapp.model.Voto
import com.squareup.picasso.Picasso

class DetalheFilmeActivity : AppCompatActivity() {

    private lateinit var ivPosterGrande: ImageView
    private lateinit var tvNomeDetalhe: TextView
    private lateinit var tvGeneroDetalhe: TextView
    private lateinit var tvStatusVoto: TextView
    private lateinit var btnVotarFilme: Button
    private lateinit var votoDAO: VotoDAO

    private var login: String = ""
    private var filmeId: String = ""
    private var filmeNome: String = ""
    private var filmeGenero: String = ""
    private var filmeFoto: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalhe_filme)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        ivPosterGrande = findViewById(R.id.ivPosterGrande)
        tvNomeDetalhe = findViewById(R.id.tvNomeDetalhe)
        tvGeneroDetalhe = findViewById(R.id.tvGeneroDetalhe)
        tvStatusVoto = findViewById(R.id.tvStatusVoto)
        btnVotarFilme = findViewById(R.id.btnVotarFilme)
        votoDAO = VotoDAO(this)

        login = intent.getStringExtra("login") ?: ""
        filmeId = intent.getStringExtra("filmeId") ?: ""
        filmeNome = intent.getStringExtra("filmeNome") ?: ""
        filmeGenero = intent.getStringExtra("filmeGenero") ?: ""
        filmeFoto = intent.getStringExtra("filmeFoto")

        tvNomeDetalhe.text = filmeNome
        tvGeneroDetalhe.text = filmeGenero

        if (filmeFoto.isNullOrBlank()) {
            ivPosterGrande.setImageResource(R.drawable.ic_filme_padrao)
        } else {
            Picasso.get()
                .load(filmeFoto)
                .placeholder(R.drawable.ic_filme_padrao)
                .error(R.drawable.ic_filme_padrao)
                .into(ivPosterGrande)
        }

        verificarBloqueio()
    }

    private fun verificarBloqueio() {
        val votoAtual = votoDAO.getVotoByLogin(login)
        if (votoAtual != null && votoAtual.confirmado == 1) {
            btnVotarFilme.isEnabled = false
            tvStatusVoto.text = "Seu voto já foi confirmado e não pode mais ser alterado."
        } else if (votoAtual?.filmeId == filmeId) {
            tvStatusVoto.text = "Este é o seu filme selecionado atualmente."
        }
    }

    fun votar(view: View) {
        val votoAtual = votoDAO.getVotoByLogin(login)
        if (votoAtual != null && votoAtual.confirmado == 1) {
            Toast.makeText(this, "Voto já confirmado!", Toast.LENGTH_SHORT).show()
            return
        }

        if (votoAtual == null) {
            val novoVoto = Voto(
                login = login,
                filmeId = filmeId,
                filmeNome = filmeNome,
                confirmado = 0
            )
            votoDAO.addVoto(novoVoto)
        } else {
            val votoAtualizado = votoAtual.copy(
                filmeId = filmeId,
                filmeNome = filmeNome
            )
            votoDAO.updateVoto(votoAtualizado)
        }

        Toast.makeText(this, "Voto em \"$filmeNome\" salvo!", Toast.LENGTH_SHORT).show()
        finish()
    }
}