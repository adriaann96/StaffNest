package com.example.staffnest.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.AsistenciaApi
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.estadoEntrada
import com.example.staffnest.network.formatearFechaHora
import com.example.staffnest.network.minutosTrabajados
import com.example.staffnest.network.rememberDatosAsistencias
import com.example.staffnest.network.salidaTemprana
import java.time.Instant

@Composable
fun HistorialAsistenciaEmpleado(
    regresar: () -> Unit
) {
    val usuario = SesionActual.usuario ?: return
    val datos = rememberDatosAsistencias(usuario.id)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = regresar) {
            Text("Regresar")
        }

        Text(
            "Historial de asistencia",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        ContenidoAsistencias(datos) { asistencias ->
            val historial = asistencias.filter {
                it.entrada != null ||
                        !Instant.parse(it.inicioProgramado).isAfter(Instant.now())
            }.sortedByDescending { it.inicioProgramado }

            if (historial.isEmpty()) {
                Text("No hay registros de asistencia.")
            }

            historial.forEach { asistencia ->
                TarjetaRegistroEmpleado(asistencia)
            }
        }
    }
}

@Composable
fun TarjetaRegistroEmpleado(asistencia: AsistenciaApi) {
    val minutos = minutosTrabajados(asistencia)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(
                alpha = 0.10f
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                asistencia.nombreTurno,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text("Turno: ${formatearFechaHora(asistencia.inicioProgramado)}")
            Text("Entrada: ${formatearFechaHora(asistencia.entrada)}")
            Text("Salida: ${formatearFechaHora(asistencia.salida)}")

            Text(
                estadoEntrada(asistencia),
                color = if (asistencia.estatusEntrada == "entrada_tardia")
                    MaterialTheme.colorScheme.error else
                        MaterialTheme.colorScheme.primary
            )

            if (asistencia.entrada != null && asistencia.salida != null) {
                Text("Horas trabajadas: ${minutos / 60} h ${minutos % 60} min")

                if (salidaTemprana(asistencia)) {
                    Text(
                        "Salida temprana",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else if (asistencia.entrada != null) {
                Text("Salida pendiente")
            }
        }
    }
}