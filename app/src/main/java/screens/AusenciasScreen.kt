package com.example.staffnest.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.AusenciaAlta
import com.example.staffnest.model.AusenciaApi
import com.example.staffnest.model.PersonalApi
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.consultarPaginas
import com.example.staffnest.network.fechaActual
import com.example.staffnest.network.nombreCatalogo
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberConsulta
import com.example.staffnest.network.rememberDatosPersonal
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.collections.map

@Composable
fun GestionAusencias() {
    if (SesionActual.usuario?.rol != "responsable") return

    val ausencias = rememberConsulta {
        consultarPaginas(RetrofitClient.api::obtenerAusencias)
    }

    val datosPersonal = rememberDatosPersonal(true)

    val empleados = datosPersonal.personal.orEmpty().filter {
        it.rol == "empleado"
    }

    var mostrarAlta by rememberSaveable { mutableStateOf(false) }

    if (mostrarAlta) {
        FormularioAusencia(
            empleados = empleados.filter {
                it.estatus != "baja" && it.estatus != "transferido"
            },
            cancelar = { mostrarAlta = false },
            completar = {
                mostrarAlta = false
                ausencias.reintentar()
            }
        )
    } else {
        Button(
            enabled = datosPersonal.personal != null,
            modifier = Modifier.fillMaxWidth(),
            onClick = { mostrarAlta = true }
        ) {
            Text("Registrar ausencia")
        }
    }

    if (datosPersonal.personal == null && !datosPersonal.cargando) {
        Text(datosPersonal.mensaje)

        TextButton(onClick = datosPersonal.reintentar) {
            Text("Reintentar")
        }
    }

    Text(
        "Ausencias registradas",
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold
    )

    ContenidoConsulta(ausencias) { lista ->
        if (lista.isEmpty()) {
            Text("No hay ausencias registradas.")
        }

        lista.forEach { ausencia ->
            val empleado = empleados.firstOrNull {
                it.id == ausencia.usuarioId
            }

            TarjetaAusencia(
                ausencia = ausencia,
                nombre = empleado?.let {
                    "${it.nombre} ${it.apellido}"
                } ?: "Usuario #${ausencia.usuarioId}"
            )
        }
    }
}

@Composable
fun FormularioAusencia(
    empleados: List<PersonalApi>,
    cancelar: () -> Unit,
    completar: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var empleadoId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    var tipo by rememberSaveable { mutableStateOf("Permiso") }

    var inicio by rememberSaveable { mutableStateOf(fechaActual().toString()) }

    var fin by rememberSaveable { mutableStateOf(fechaActual().toString()) }

    var confirmar by rememberSaveable { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    val empleado = empleados.firstOrNull {
        it.id == empleadoId
    }

    val fechaInicio = runCatching {
        LocalDate.parse(inicio)
    }.getOrNull()

    val fechaFin = runCatching {
        LocalDate.parse(fin)
    }.getOrNull()

    val valido = empleado != null &&
            fechaInicio != null &&
            fechaFin != null &&
            fechaInicio >= fechaActual() &&
            fechaFin >= fechaInicio

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Nueva ausencia",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            SelectorPersonal(
                titulo = empleado?.let {
                    "${it.nombre} ${it.apellido}"
                } ?: "Seleccionar empleado",
                opciones = empleados.map {
                    "${it.id} - ${it.nombre} ${it.apellido}"
                },
                habilitado = !guardando,
                seleccionar = {
                    empleadoId = it.substringBefore(" - ").toIntOrNull()
                }
            )

            SelectorPersonal(
                titulo = tipo,
                opciones = listOf("Permiso", "Vacaciones"),
                habilitado = !guardando,
                seleccionar = { tipo = it }
            )

            OutlinedTextField(
                value = inicio,
                onValueChange = { inicio = it },
                label = { Text("Fecha de inicio (AAAA-MM-DD)") },
                singleLine = true,
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = fin,
                onValueChange = { fin = it },
                label = { Text("Fecha de fin (AAAA-MM-DD)") },
                singleLine = true,
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                "La fecha de inicio debe ser hoy o posterior.",
                fontSize = 13.sp
            )

            Button(
                enabled = valido && !guardando,
                modifier = Modifier.fillMaxWidth(),
                onClick = { confirmar = true }
            ) {
                Text(if (guardando) "Guardando..." else "Registrar")
            }

            TextButton(
                enabled = !guardando,
                onClick = cancelar
            ) {
                Text("Cancelar")
            }

            if (mensaje.isNotBlank()) {
                Text(mensaje)
            }
        }
    }

    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Confirmar ausencia") },
            text = {
                Text(
                    "Se registrará la ausencia de ${empleado?.nombre} " +
                            "del $inicio al $fin. Esta operación puede " +
                            "eliminar los turnos futuros."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = valido && !guardando,
                    onClick = {
                        val id = empleadoId

                        if (id != null && valido) {
                            confirmar = false
                            guardando = true
                            mensaje = ""

                            scope.launch {
                                try {
                                    val resultado = peticion { token ->
                                        RetrofitClient.api.crearAusencia(
                                            token,
                                            AusenciaAlta(
                                                usuarioId = id,
                                                tipo = if (tipo == "Permiso") {
                                                    "permiso"
                                                } else {
                                                    "vacaciones"
                                                },
                                                fechaInicio = inicio,
                                                fechaFin = fin
                                            )
                                        )
                                    }

                                    if (resultado.exito) {
                                        completar()
                                    } else {
                                        mensaje = resultado.mensaje
                                    }
                                } finally {
                                    guardando = false
                                }
                            }
                        }
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun TarjetaAusencia(
    ausencia: AusenciaApi,
    nombre: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(
                alpha = 0.08f
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                nombre,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Text(nombreCatalogo(ausencia.tipo))
            Text("Inicio: ${ausencia.fechaInicio}")
            Text("Fin: ${ausencia.fechaFin}")

            if (ausencia.solicitudId != null) {
                Text(
                    "Originada por una solicitud.",
                    fontSize = 13.sp
                )
            }
        }
    }
}