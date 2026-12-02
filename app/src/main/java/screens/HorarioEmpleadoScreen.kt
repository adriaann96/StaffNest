package com.example.staffnest.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.AsistenciaApi
import com.example.staffnest.network.DatosAsistencias
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.fechaActual
import com.example.staffnest.network.fechaLocal
import com.example.staffnest.network.formatearFechaHora
import com.example.staffnest.network.rememberHorarioLocal

@Composable
fun HorarioEmpleado() {
    val usuario = SesionActual.usuario ?: return
    val datos = rememberHorarioLocal()
    val hoy = fechaActual()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text(
            "Mi horario",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        if (datos.desdeCache) {
            Text(
                datos.mensaje,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        } else if (datos.asistencias != null && datos.mensaje.isNotBlank()) {
            Text(datos.mensaje)
        }

        ContenidoAsistencias(datos) { asistencias ->
            val horarios = asistencias.filter {
                fechaLocal(it.finProgramado) >= hoy
            }.sortedBy { it.inicioProgramado }

            if (horarios.isEmpty()) {
                Text("No tienes turnos programados.")
            }

            horarios.forEach { asistencia ->
                TarjetaHorarioEmpleado(asistencia)

                if (!datos.desdeCache &&
                    (fechaLocal(asistencia.inicioProgramado) == hoy ||
                            fechaLocal(asistencia.finProgramado) == hoy)
                ) {
                    key(asistencia.id) {
                        TareasAsistencia(asistencia.id)
                    }
                }
            }
        }

        if (!datos.desdeCache) {
            TareasDiarias()
        }
    }
}

@Composable
fun TarjetaHorarioEmpleado(asistencia: AsistenciaApi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(
                alpha = 0.10f
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                asistencia.nombreTurno,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text("Inicio: ${formatearFechaHora(asistencia.inicioProgramado)}")
            Text("Fin: ${formatearFechaHora(asistencia.finProgramado)}")
            Text("Tolerancia de entrada: ${asistencia.toleranciaInicio} min")
            Text("Tolerancia de salida: ${asistencia.toleranciaFin} min")
        }
    }
}

@Composable
fun ContenidoAsistencias(
    datos: DatosAsistencias,
    contenido: @Composable (List<AsistenciaApi>) -> Unit
) {
    when {
        datos.cargando -> CircularProgressIndicator()

        datos.asistencias == null -> {
            Text(
                datos.mensaje.ifBlank {
                    "No fue posible consultar las asistencias."
                }
            )

            Button(onClick = datos.reintentar) {
                Text("Reintentar")
            }
        }

        else -> {
            contenido(datos.asistencias)

            Button(onClick = datos.reintentar) {
                Text("Actualizar")
            }
        }
    }
}