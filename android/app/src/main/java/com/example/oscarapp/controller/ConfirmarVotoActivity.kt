package com.example.oscarapp.controller

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.oscarapp.R
import com.example.oscarapp.api.BackendApi
import com.example.oscarapp.data.dao.VotoDAO
import com.example.oscarapp.model.Voto
import com.example.oscarapp.model.VotoRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ConfirmarVotoActivity : AppCompatActivity() {
    private lateinit var tvFilme: TextView
    private lateinit var tvDiretor: TextView
    private lateinit var etToken: EditText
    private lateinit var btnConfirmar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var votoDAO: VotoDAO
    private lateinit var backendApi: BackendApi
    private var login: String = ""
    private var voto: Voto? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_confirmar_voto)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvFilme = findViewById(R.id.tvFilme)
        tvDiretor = findViewById(R.id.tvDiretor)
        etToken = findViewById(R.id.etToken)
        btnConfirmar = findViewById(R.id.btnConfirmar)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)
        votoDAO = VotoDAO(this)

        login = intent.getStringExtra("login") ?: ""

        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        backendApi = retrofit.create(BackendApi::class.java)

        carregarVoto()
    }

    private fun carregarVoto() {
        voto = votoDAO.getVotoByLogin(login)

        tvFilme.text = "Filme: " + (voto?.filmeNome ?: "nenhum filme escolhido")
        tvDiretor.text = "Diretor: " + (voto?.diretorNome ?: "nenhum diretor escolhido")

        if (voto != null && voto!!.confirmado == 1) {
            bloquear()
        }
    }

    fun confirmar(view: View) {
        val votoAtual = voto

        if (votoAtual == null || votoAtual.filmeId == null || votoAtual.diretorId == null) {
            mostrarDialogo("Voto incompleto", "Escolha um filme e um diretor antes de confirmar.")
            return
        }

        val token = etToken.text.toString().trim().toIntOrNull()
        if (token == null) {
            mostrarDialogo("Token obrigatório", "Informe o token de votação.")
            return
        }

        enviarVoto(votoAtual, token)
    }

    private fun enviarVoto(votoAtual: Voto, token: Int) {
        lifecycleScope.launch {
            try {
                mostrarCarregando()
                val resposta = withContext(Dispatchers.IO) {
                    backendApi.votar(VotoRequest(login, token,
                        votoAtual.filmeId!!, votoAtual.diretorId!!))
                }

                val confirmado = votoAtual.copy(confirmado = 1)
                votoDAO.updateVoto(confirmado)
                voto = confirmado
                bloquear()

                mostrarDialogo("Sucesso", resposta.mensagem)
            } catch (e: HttpException) {
                Log.e("ConfirmarVotoActivity", "Voto recusado pelo servidor", e)
                val mensagem = lerErro(e)
                when (e.code()) {
                    401 -> mostrarDialogo("Falha", "Token inválido. $mensagem")
                    400 -> mostrarDialogo("Falha", mensagem)
                    else -> mostrarDialogo("Falha", "Erro no servidor. Tente novamente.")
                }
            } catch (e: Exception) {
                Log.e("ConfirmarVotoActivity", "Erro de rede", e)
                mostrarDialogo("Falha", "Não foi possível conectar ao servidor.")
            } finally {
                esconderCarregando()
            }
        }
    }

    private fun lerErro(e: HttpException): String {
        return try {
            val corpo = e.response()?.errorBody()?.string()
            JSONObject(corpo ?: "").getString("erro")
        } catch (ex: Exception) {
            "Não foi possível registrar o voto."
        }
    }

    private fun bloquear() {
        etToken.isEnabled = false
        btnConfirmar.isEnabled = false
        tvStatus.text = "Seu voto já foi confirmado e não pode mais ser alterado."
    }

    private fun mostrarDialogo(titulo: String, mensagem: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun mostrarCarregando() {
        progressBar.visibility = ProgressBar.VISIBLE
        btnConfirmar.visibility = Button.GONE
    }

    private fun esconderCarregando() {
        progressBar.visibility = ProgressBar.GONE
        btnConfirmar.visibility = Button.VISIBLE
    }
}