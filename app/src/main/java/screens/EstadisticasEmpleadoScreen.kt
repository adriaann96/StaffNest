package com.example.staffnest.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.fechaActual
import com.example.staffnest.network.fechaLocal
import com.example.staffnest.network.minutosTrabajados
import com.example.staffnest.network.rememberDatosAsistencias
import com.example.staffnest.network.salidaTemprana
import java.time.Instant

@Composable
fun EstadisticasEmpleado(
    verHistorial: () -> Unit
) {
    val usuario = SesionActual.usuario ?: return
    val datos = rememberDatosAsistencias(usuario.id)

    var periodo by rememberSaveable {
        mutableStateOf("Últimos 30 días")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text(
            "Mis estadísticas",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        SelectorPersonal(
            titulo = periodo,
            opciones = listOf(
                "Hoy",
                "Últimos 15 días",
                "Últimos 30 días"
            ),
            seleccionar = { periodo = it }
        )

        ContenidoAsistencias(datos) { asistencias ->
            val hoy = fechaActual()

            val desde = when (periodo) {
                "Hoy" -> hoy
                "Últimos 15 días" -> hoy.minusDays(14)
                else -> hoy.minusDays(29)
            }

            val registros = asistencias.filter {
                fechaLocal(it.inicioProgramado) in desde..hoy
            }

            val presentes = registros.count {
                it.entrada != null
            }

            val sinRegistro = registros.count {
                it.entrada == null &&
                        Instant.parse(it.finProgramado)
                            .isBefore(Instant.now())
            }

            val retrasos = registros.count {
                it.estatusEntrada == "entrada_tardia"
            }

            val salidasTempranas = registros.count {
                salidaTemprana(it)
            }

            val minutos = registros.sumOf {
                minutosTrabajados(it)
            }

            Text(
                "Resumen de asistencias",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TarjetaEstadisticaEmpleado(
                    "Asistencias",
                    presentes.toString(),
                    Modifier.weight(1f)
                )

                TarjetaEstadisticaEmpleado(
                    "Turnos sin entrada",
                    sinRegistro.toString(),
                    Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TarjetaEstadisticaEmpleado(
                    "Salida temprana",
                    salidasTempranas.toString(),
                    Modifier.weight(1f)
                )

                TarjetaEstadisticaEmpleado(
                    "Retrasos",
                    retrasos.toString(),
                    Modifier.weight(1f)
                )
            }

            TarjetaEstadisticaEmpleado(
                "Horas trabajadas",
                "${minutos / 60} h ${minutos % 60} min",
                Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = verHistorial,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ver registro detallado")
        }
    }
}

@Composable
fun TarjetaEstadisticaEmpleado(
    titulo: String,
    numero: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(
                alpha = 0.10f
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(titulo, fontSize = 14.sp)

            Text(
                numero,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}