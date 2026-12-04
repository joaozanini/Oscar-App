package com.example.oscarapp.controller

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.oscarapp.R
import com.example.oscarapp.api.ProfessorApi
import com.example.oscarapp.data.dao.VotoDAO
import com.example.oscarapp.model.Diretor
import com.example.oscarapp.model.Voto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class DiretoresActivity : AppCompatActivity() {

    private lateinit var rgDiretores: RadioGroup
    private lateinit var tvStatusDiretor: TextView
    private lateinit var btnVotarDiretor: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var votoDAO: VotoDAO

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
        setContentView(R.layout.activity_diretores)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rgDiretores = findViewById(R.id.rgDiretores)
        tvStatusDiretor = findViewById(R.id.tvStatusDiretor)
        btnVotarDiretor = findViewById(R.id.btnVotarDiretor)
        progressBar = findViewById(R.id.progressBar)
        votoDAO = VotoDAO(this)

        login = intent.getStringExtra("login") ?: ""

        carregarDiretores()
    }

    private fun mostrarCarregando() {
        progressBar.visibility = View.VISIBLE
        btnVotarDiretor.isEnabled = false
    }

    private fun esconderCarregando() {
        progressBar.visibility = View.GONE
    }

    private fun carregarDiretores() {
        mostrarCarregando()

        lifecycleScope.launch {
            try {
                val diretores = withContext(Dispatchers.IO) {
                    professorApi.getDiretores()
                }

                val votoAtual = votoDAO.getVotoByLogin(login)
                val jaConfirmado = votoAtual != null && votoAtual.confirmado == 1

                rgDiretores.removeAllViews()
                for (diretor in diretores) {
                    val rb = RadioButton(this@DiretoresActivity)
                    rb.id = View.generateViewId()
                    rb.text = diretor.nome
                    rb.textSize = 18f
                    rb.setPadding(8, 16, 8, 16)
                    rb.tag = diretor

                    if (votoAtual?.diretorId == diretor.id) {
                        rb.isChecked = true
                    }
                    if (jaConfirmado) {
                        rb.isEnabled = false
                    }

                    rgDiretores.addView(rb)
                }

                if (jaConfirmado) {
                    btnVotarDiretor.isEnabled = false
                    tvStatusDiretor.text = "Seu voto já foi confirmado e não pode mais ser alterado."
                } else {
                    btnVotarDiretor.isEnabled = true
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@DiretoresActivity,
                    "Erro ao carregar diretores. Verifique sua internet.",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                esconderCarregando()
            }
        }
    }

    fun votar(view: View) {
        val votoAtual = votoDAO.getVotoByLogin(login)
        if (votoAtual != null && votoAtual.confirmado == 1) {
            Toast.makeText(this, "Voto já confirmado!", Toast.LENGTH_SHORT).show()
            return
        }

        val idSelecionado = rgDiretores.checkedRadioButtonId
        if (idSelecionado == -1) {
            Toast.makeText(this, "Selecione um diretor", Toast.LENGTH_SHORT).show()
            return
        }

        val rbSelecionado = findViewById<RadioButton>(idSelecionado)
        val diretorEscolhido = rbSelecionado.tag as Diretor

        if (votoAtual == null) {
            val novoVoto = Voto(
                login = login,
                diretorId = diretorEscolhido.id,
                diretorNome = diretorEscolhido.nome,
                confirmado = 0
            )
            votoDAO.addVoto(novoVoto)
        } else {
            val votoAtualizado = votoAtual.copy(
                diretorId = diretorEscolhido.id,
                diretorNome = diretorEscolhido.nome
            )
            votoDAO.updateVoto(votoAtualizado)
        }

        Toast.makeText(this, "Voto em \"${diretorEscolhido.nome}\" salvo!", Toast.LENGTH_SHORT).show()
        finish()
    }
}