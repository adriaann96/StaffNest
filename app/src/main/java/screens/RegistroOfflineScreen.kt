package com.example.staffnest.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.local.AsistenciaProvisional
import com.example.staffnest.local.consultarAsistenciaOffline
import com.example.staffnest.local.registrarMarcaOffline
import com.example.staffnest.local.tipoMarcaDisponible
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.formatearFechaHora
import com.example.staffnest.network.obtenerUbicacion
import com.example.staffnest.network.tieneUbicacionPrecisa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import kotlin.time.Duration.Companion.seconds


//En lugar de modificar el que ya existía, se hizo una copia similar.
@Composable
fun RegistroOffline(reintentar: () -> Unit) {
    val contexto = LocalContext.current
    val usuario = SesionActual.usuario ?: return
    val scope = rememberCoroutineScope()

    var asistencias by remember(usuario.id) {
        mutableStateOf<List<AsistenciaProvisional>>(emptyList())
    }

    var intento by remember { mutableStateOf(0) }
    var cargando by remember { mutableStateOf(true) }
    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var ahora by remember { mutableStateOf(Instant.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            ahora = Instant.now()
            delay(1.seconds)
        }
    }

    LaunchedEffect(usuario.id, intento) {
        cargando = true

        try {
            asistencias = consultarAsistenciaOffline(contexto)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            asistencias = emptyList()
            mensaje = "No hay información offline disponible."
        } finally {
            cargando = false
        }
    }

    val solicitarUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        mensaje = if (
            permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true
        ) {
            "Ubicación autorizada. Intenta nuevamente."
        } else {
            "Se requiere permiso de ubicación."
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Modo sin conexión",
            color = MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Bold
        )

        Text("Las asistencias se guardarán en el dispositivo hasta recuperar la conexión.")

        if (cargando) {
            CircularProgressIndicator()
        } else {
            val disponibles = asistencias.filter {
                tipoMarcaDisponible(it, ahora) != null ||
                        it.entradaPendiente != null ||
                        it.salidaPendiente != null
            }

            if (disponibles.isEmpty()) {
                Text("No hay asistencias disponibles.")
            }

            disponibles.forEach { datos ->
                val asistencia = datos.asistencia
                val tipo = tipoMarcaDisponible(datos, ahora)

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            asistencia.nombreTurno,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )

                        Text("Inicio: " + formatearFechaHora(asistencia.inicioProgramado))

                        Text("Fin: " + formatearFechaHora(asistencia.finProgramado))

                        Text("Entrada: " + formatearFechaHora(datos.entrada))

                        if (datos.entradaPendiente != null) {
                            Text(
                                "Entrada pendiente de sincronización.",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 14.sp
                            )
                        }

                        Text("Salida: " + formatearFechaHora(datos.salida))

                        if (datos.salidaPendiente != null) {
                            Text(
                                "Salida pendiente de sincronización.",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 14.sp
                            )
                        }

                        if (tipo != null) {
                            Button(
                                enabled = !guardando,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    if (!tieneUbicacionPrecisa(contexto)) {
                                        solicitarUbicacion.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    } else {
                                        guardando = true
                                        mensaje = "Consultando ubicación..."

                                        scope.launch {
                                            try {
                                                val ubicacion = obtenerUbicacion(contexto)

                                                if (ubicacion == null) {
                                                    mensaje = "No fue posible obtener tu ubicación."
                                                } else {
                                                    val resultado =
                                                        registrarMarcaOffline(
                                                            contexto,
                                                            asistencia.id,
                                                            tipo,
                                                            ubicacion
                                                        )

                                                    mensaje = resultado.mensaje

                                                    if (resultado.exito) {
                                                        intento++
                                                    }
                                                }
                                            } finally {
                                                guardando = false
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    when {
                                        guardando -> "Registrando..."
                                        tipo == "entrada" -> "Registrar entrada"
                                        else -> "Registrar salida"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (mensaje.isNotBlank()) {
            Text(mensaje)
        }

        Button(
            enabled = !guardando,
            onClick = reintentar
        ) {
            Text("Reintentar conexión")
        }
    }
}