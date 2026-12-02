package com.example.staffnest.network

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.staffnest.model.AsistenciaApi
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class DatosAsistencias(
    val asistencias: List<AsistenciaApi>?,
    val cargando: Boolean,
    val mensaje: String,
    val reintentar: () -> Unit
)

suspend fun consultarAsistencias(
    usuarioId: Int? = null
): ResultadoPeticion<List<AsistenciaApi>> {
    val asistencias = mutableListOf<AsistenciaApi>()
    var offset = 0

    while (true) {
        val resultado = peticion { token ->
            RetrofitClient.api.obtenerAsistencias(
                token, usuarioId, 100, offset
            )
        }

        val pagina = resultado.datos

        if (!resultado.exito || pagina == null) {
            return ResultadoPeticion(
                mensaje = resultado.mensaje.ifBlank {
                    "No fue posible consultar las asistencias."
                }
            )
        }

        asistencias.addAll(pagina)

        if (pagina.size < 100) break

        offset += pagina.size
    }

    return ResultadoPeticion(datos = asistencias, exito = true)
}

@Composable
fun rememberDatosAsistencias(
    usuarioId: Int? = null
): DatosAsistencias {
    val usuario = SesionActual.usuario

    var asistencias by remember(usuario, usuarioId) {
        mutableStateOf<List<AsistenciaApi>?>(null)
    }
    var mensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(true) }
    var intento by remember { mutableStateOf(0) }

    LaunchedEffect(usuario, usuarioId, intento) {
        cargando = true
        mensaje = ""
        asistencias = null

        val resultado = consultarAsistencias(usuarioId)

        asistencias = resultado.datos
        mensaje = resultado.mensaje
        cargando = false
    }

    return DatosAsistencias(
        asistencias, cargando, mensaje,
        reintentar = { intento++ }
    )
}

fun formatearFechaHora(fecha: String?): String {
    if (fecha == null) return "-"

    return runCatching {
        Instant.parse(fecha)
            .atZone(ZoneId.of("America/Monterrey"))
            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
    }.getOrDefault("-")
}