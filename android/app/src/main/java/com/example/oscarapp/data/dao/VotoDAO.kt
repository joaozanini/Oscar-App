package com.example.oscarapp.data.dao

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.oscarapp.data.db.DBHelper
import com.example.oscarapp.model.Voto

class VotoDAO(private val context: Context) {

    private val dbHelper = DBHelper(context)

    fun addVoto(voto: Voto): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("login", voto.login)
            put("filme_id", voto.filmeId)
            put("filme_nome", voto.filmeNome)
            put("diretor_id", voto.diretorId)
            put("diretor_nome", voto.diretorNome)
            put("confirmado", voto.confirmado)
        }
        val id = db.insert(DBHelper.TABLE_NAME, null, values)
        db.close()
        return id
    }

    fun getVotoByLogin(login: String): Voto? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(DBHelper.TABLE_NAME, null,
            "login=?", arrayOf(login), null, null, null)

        var voto: Voto? = null
        if (cursor.moveToFirst()) {
            val filmeId = cursor.getString(cursor.getColumnIndexOrThrow("filme_id"))
            val filmeNome = cursor.getString(cursor.getColumnIndexOrThrow("filme_nome"))
            val diretorId = cursor.getString(cursor.getColumnIndexOrThrow("diretor_id"))
            val diretorNome = cursor.getString(cursor.getColumnIndexOrThrow("diretor_nome"))
            val confirmado = cursor.getInt(cursor.getColumnIndexOrThrow("confirmado"))
            voto = Voto(login, filmeId, filmeNome, diretorId, diretorNome, confirmado)
        }
        cursor.close()
        db.close()
        return voto
    }

    fun updateVoto(voto: Voto): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("filme_id", voto.filmeId)
            put("filme_nome", voto.filmeNome)
            put("diretor_id", voto.diretorId)
            put("diretor_nome", voto.diretorNome)
            put("confirmado", voto.confirmado)
        }
        val rowsAffected = db.update(DBHelper.TABLE_NAME, values,
            "login=?", arrayOf(voto.login))
        db.close()
        return rowsAffected
    }
}
