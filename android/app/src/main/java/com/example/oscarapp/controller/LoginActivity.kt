package com.example.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.oscarapp.R
import com.example.oscarapp.api.BackendApi
import com.example.oscarapp.api.ProfessorApi
import com.example.oscarapp.data.dao.VotoDAO
import com.example.oscarapp.model.LoginRequest
import com.example.oscarapp.model.LoginResponse
import com.example.oscarapp.model.Voto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class LoginActivity : AppCompatActivity() {
    private lateinit var etLogin: EditText
    private lateinit var etSenha: EditText
    private lateinit var btnEntrar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var backendApi: BackendApi
    private lateinit var professorApi: ProfessorApi
    private lateinit var votoDAO: VotoDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etLogin = findViewById(R.id.etLogin)
        etSenha = findViewById(R.id.etSenha)
        btnEntrar = findViewById(R.id.btnEntrar)
        progressBar = findViewById(R.id.progressBar)
        votoDAO = VotoDAO(this)

        val retrofitBackend = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        backendApi = retrofitBackend.create(BackendApi::class.java)

        val retrofitProfessor = Retrofit.Builder()
            .baseUrl("http://200.236.3.97/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        professorApi = retrofitProfessor.create(ProfessorApi::class.java)
    }

    fun entrar(view: View) {
        val login = etLogin.text.toString().trim()
        val senha = etSenha.text.toString()

        if (login.isNotEmpty() && senha.isNotEmpty()) {
            fazerLogin(login, senha)
        } else {
            Toast.makeText(this, "Informe o login e a senha", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fazerLogin(login: String, senha: String) {
        lifecycleScope.launch {
            try {
                mostrarCarregando()
                val resposta = withContext(Dispatchers.IO) {
                    backendApi.login(LoginRequest(login, senha))
                }

                atualizarVotoLocal(login, resposta)

                etSenha.setText("")

                val intent = Intent(this@LoginActivity, BoasVindasActivity::class.java)
                intent.putExtra("login", login)
                intent.putExtra("nome", resposta.nome)
                intent.putExtra("token", resposta.token)
                startActivity(intent)
            } catch (e: HttpException) {
                Log.e("LoginActivity", "Login recusado pelo servidor", e)
                if (e.code() == 401) {
                    Toast.makeText(this@LoginActivity,
                        "Login ou senha incorretos", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@LoginActivity,
                        "Erro no servidor. Tente novamente.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("LoginActivity", "Erro ao fazer login", e)
                Toast.makeText(this@LoginActivity,
                    "Não foi possível conectar ao servidor", Toast.LENGTH_SHORT).show()
            } finally {
                esconderCarregando()
            }
        }
    }

    private suspend fun atualizarVotoLocal(login: String, resposta: LoginResponse) {
        val voto = votoDAO.getVotoByLogin(login)

        if (resposta.jaVotou) {
            if (voto == null || voto.confirmado == 0) {
                val filmes = withContext(Dispatchers.IO) {
                    professorApi.getFilmes()
                }
                val diretores = withContext(Dispatchers.IO) {
                    professorApi.getDiretores()
                }

                var filmeNome: String? = null
                for (filme in filmes) {
                    if (filme.id == resposta.filmeId) {
                        filmeNome = filme.nome
                    }
                }

                var diretorNome: String? = null
                for (diretor in diretores) {
                    if (diretor.id == resposta.diretorId) {
                        diretorNome = diretor.nome
                    }
                }

                val votoConfirmado = Voto(login, resposta.filmeId, filmeNome,
                    resposta.diretorId, diretorNome, 1)

                if (voto == null) {
                    votoDAO.addVoto(votoConfirmado)
                } else {
                    votoDAO.updateVoto(votoConfirmado)
                }
            }
        } else {
            if (voto != null && voto.confirmado == 1) {
                votoDAO.updateVoto(Voto(login, voto.filmeId, voto.filmeNome,
                    voto.diretorId, voto.diretorNome, 0))
            }
        }
    }

    private fun mostrarCarregando() {
        progressBar.visibility = ProgressBar.VISIBLE
        btnEntrar.visibility = Button.GONE
    }

    private fun esconderCarregando() {
        progressBar.visibility = ProgressBar.GONE
        btnEntrar.visibility = Button.VISIBLE
    }
}
