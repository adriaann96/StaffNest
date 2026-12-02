package com.example.staffnest.network

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.staffnest.model.AsistenciaApi
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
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

fun fechaLocal(fecha: String): LocalDate {
    return Instant.parse(fecha)
        .atZone(ZoneId.of("America/Monterrey"))
        .toLocalDate()
}

fun fechaActual(): LocalDate {
    return LocalDate.now(ZoneId.of("America/Monterrey"))
}

fun minutosTrabajados(asistencia: AsistenciaApi): Long {
    val entrada = asistencia.entrada ?: return 0
    val salida = asistencia.salida ?: return 0

    return Duration.between(
        Instant.parse(entrada),
        Instant.parse(salida)
    ).toMinutes().coerceAtLeast(0)
}

fun salidaTemprana(asistencia: AsistenciaApi): Boolean {
    val salida = asistencia.salida ?: return false

    return Instant.parse(salida).isBefore(
        Instant.parse(asistencia.finProgramado)
            .minusSeconds(asistencia.toleranciaFin * 60L)
    )
}

fun estadoEntrada(asistencia: AsistenciaApi): String {
    return when (asistencia.estatusEntrada) {
        "entrada_temprana" -> "Entrada temprana"
        "a_tiempo" -> "A tiempo"
        "entrada_tardia" -> "Entrada tardía"
        else -> "Sin entrada registrada"
    }
}