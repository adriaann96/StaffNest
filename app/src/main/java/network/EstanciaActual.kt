package com.example.staffnest.network

import androidx.compose.material3.AppBarMenuState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.currentCompositeKeyHash
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.staffnest.model.EstanciaApi
import com.example.staffnest.model.SalaApi

class DatosEstancia(
    val estancia: EstanciaApi?,
    val salas: List<SalaApi>?,
    val mensaje: String,
    val cargando: Boolean,
    val reintentar: () -> Unit
)

@Composable
fun rememberDatosEstancia(verSalas: Boolean): DatosEstancia {
    val usuario = SesionActual.usuario
    val estanciaId = usuario?.estancia_id

    var estancia by remember(usuario) { mutableStateOf<EstanciaApi?>(null) }
    var salas by remember(usuario) { mutableStateOf<List<SalaApi>?>(null) }
    var mensaje by remember(usuario) { mutableStateOf("") }
    var cargando by remember(usuario) { mutableStateOf(true) }
    var intento by remember(usuario) { mutableStateOf(0) }

    LaunchedEffect(usuario, verSalas, intento) {
        estancia = null
        salas = null
        mensaje = ""
        cargando = true

        if (estanciaId == null) {
            mensaje = "No tienes una estancia asignada."
        } else {
            val resultado = peticion { token ->
                RetrofitClient.api.obtenerEstancia(token, estanciaId)
            }

            if (resultado.exito && resultado.datos != null) {
                estancia = resultado.datos

                if (verSalas) {
                    val resultadoSalas = peticion { token ->
                        RetrofitClient.api.obtenerSalas(token, estanciaId)
                    }

                    if (resultadoSalas.exito && resultadoSalas.datos != null) {
                        salas = resultadoSalas.datos
                    } else {
                        mensaje = resultadoSalas.mensaje.ifBlank {
                            "No fue posible consultar las salas."
                        }
                    }
                }
            } else {
                mensaje = resultado.mensaje.ifBlank {
                    "No fue posible consultar la estancia."
                }
            }
        }

        cargando = false
    }

    return DatosEstancia(
        estancia, salas, mensaje, cargando,
        reintentar = { intento++ }
    )
}