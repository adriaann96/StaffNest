package com.example.staffnest.network

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.staffnest.model.PersonalApi

class DatosPersonal(
    val personal: List<PersonalApi>?,
    val cargando: Boolean,
    val mensaje: String,
    val reintentar: () -> Unit
)

suspend fun consultarPersonal(
    estanciaId: Int
): ResultadoPeticion<List<PersonalApi>> {
    val personal = mutableListOf<PersonalApi>()
    var offset = 0

    while (true) {
        val resultado = peticion { token ->
            RetrofitClient.api.obtenerPersonal(token, estanciaId, 100, offset)
        }

        val pagina = resultado.datos

        if (!resultado.exito || pagina == null) {
            return ResultadoPeticion(
                mensaje = resultado.mensaje.ifBlank {
                    "No fue posible consultar el personal."
                }
            )
        }

        personal.addAll(pagina)

        if (pagina.size < 100) break

        offset += pagina.size
    }

    return ResultadoPeticion(datos = personal, exito = true)
}

@Composable
fun rememberDatosPersonal(autorizado: Boolean): DatosPersonal {
    val usuario = SesionActual.usuario
    val estanciaId = usuario?.estancia_id

    var personal by remember(usuario, autorizado) {
        mutableStateOf<List<PersonalApi>?>(null)
    }
    var mensaje by remember(usuario) { mutableStateOf("") }
    var cargando by remember(usuario) { mutableStateOf(false) }
    var intento by remember(usuario) { mutableStateOf(0) }

    LaunchedEffect(usuario, autorizado, intento) {
        personal = null
        mensaje = ""
        cargando = false

        if (autorizado && estanciaId != null) {
            cargando = true
            val resultado = consultarPersonal(estanciaId)

            personal = resultado.datos
            mensaje = resultado.mensaje
            cargando = false
        }
    }

    return DatosPersonal(
        personal, cargando, mensaje,
        reintentar = { intento++ }
    )
}