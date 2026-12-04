package com.example.staffnest.network

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.staffnest.local.SesionLocal
import com.example.staffnest.model.TokenSesion
import com.example.staffnest.model.UsuarioSesion
import java.time.Instant

object SesionActual {
    @SuppressLint("StaticFieldLeak") //Por que no quita el warning????????
    private lateinit var contexto: Context

    @Volatile
    private var token: TokenSesion? = null

    var usuario by mutableStateOf<UsuarioSesion?>(null)
        private set

    fun inicializar(context: Context) {
        contexto = context.applicationContext
    }

    @Synchronized
    fun guardar(
        nuevoToken: TokenSesion,
        nuevoUsuario: UsuarioSesion
    ) {
        SesionLocal.guardar(
            contexto, nuevoToken, nuevoUsuario
        )

        token = nuevoToken
        usuario = nuevoUsuario
    }

    fun obtenerToken(): String? {
        val actual = token ?: return null

        if (!vigente(actual)) {
            limpiar()
            return null
        }

        return "Bearer ${actual.access_token}"
    }

    fun vigente(token: TokenSesion): Boolean {
        return runCatching {
            !token.access_token.isNullOrBlank() &&
                    Instant.parse(token.expires_at)
                        .isAfter(Instant.now())
        }.getOrDefault(false)
    }

    @Synchronized
    fun limpiar() {
        token = null
        usuario = null

        if (::contexto.isInitialized) {
            SesionLocal.limpiar(contexto)
        }
    }
}