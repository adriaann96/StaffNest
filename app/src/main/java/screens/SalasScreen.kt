package com.example.staffnest.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.PersonalApi
import com.example.staffnest.model.SalaApi
import com.example.staffnest.network.rememberDatosEstancia
import com.example.staffnest.network.rememberDatosPersonal

@Composable
fun ListaSalas(
    salas: List<SalaApi>?,
    personal: List<PersonalApi>?,
    verSala: (Int) -> Unit
) {
    if (salas == null) {
        Text("Información de salas no disponible.")
    } else if (salas.isEmpty()) {
        Text("No hay salas registradas.")
    } else {
        salas.forEach { sala ->
            val presentes = personal?.count {
                it.sala_id == sala.id && it.disponibilidad == "en_turno"
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { verSala(sala.id) },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = sala.nombre,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Personal requerido: ${sala.min_personal_requerido ?: "-"}")
                    Text("Personal actual: ${presentes ?: "-"}")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun DetalleSalaReal(
    salaId: Int,
    verPersonal: Boolean = false,
    regresar: () -> Unit
) {
    val datos = rememberDatosEstancia(verSalas = true)
    val sala = datos.salas?.firstOrNull { it.id == salaId }

    val datosPersonal = rememberDatosPersonal(verPersonal)

    val asignados = datosPersonal.personal?.filter {
        it.sala_id == salaId && it.estatus !in listOf("baja", "transferido")
    }

    val presentes = asignados?.count {
        it.disponibilidad == "en_turno"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        TextButton(onClick = regresar) {
            Text("Regresar")
        }

        when {
            datos.cargando -> CircularProgressIndicator()

            datos.mensaje.isNotBlank() -> {
                Text(datos.mensaje)
                Button(onClick = datos.reintentar) {
                    Text("Reintentar")
                }
            }

            sala == null -> Text("Sala no encontrada.")

            else -> {
                Text(
                    text = sala.nombre,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Resumen de la sala.",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(15.dp))

                        Text("Personal requerido: ${sala.min_personal_requerido ?: "-"}")
                        Text("Personal actual: ${presentes ?: "-"}")
                    }
                }

                if (verPersonal) {
                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Personal asignado",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    when {
                        datosPersonal.cargando -> CircularProgressIndicator()

                        datosPersonal.mensaje.isNotBlank() -> {
                            Text(datosPersonal.mensaje)

                            Button(onClick = datosPersonal.reintentar) {
                                Text("Reintentar")
                            }
                        }

                        asignados.isNullOrEmpty() -> {
                            Text("No hay personal asignado")
                        }

                        else -> {
                            asignados.forEach { empleado ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primary.copy(
                                            alpha = 0.08f
                                        )
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Text(
                                            text = "${empleado.nombre} ${empleado.apellido}",
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text = empleado.disponibilidad.replace("_", " "),
                                            fontSize = 14.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                } else {
                    Text("No estás autorizado a consultar el personal.")
                }
            }
        }
    }
}