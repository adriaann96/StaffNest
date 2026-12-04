package com.example.staffnest.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.SnapshotApi
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.fechaActual
import com.example.staffnest.network.fechaLocal
import com.example.staffnest.network.formatearFechaHora
import com.example.staffnest.network.peticion
import kotlinx.coroutines.launch
import java.time.Instant

@Composable
fun AsistenciaGrupal() {
    val usuario = SesionActual.usuario ?: return
    val scope = rememberCoroutineScope()

    var snapshot by remember(usuario.id) {
        mutableStateOf<SnapshotApi?>(null)
    }

    var seleccion by remember {
        mutableStateOf<Set<Int>>(emptySet())
    }

    var tipo by rememberSaveable {
        mutableStateOf("entrada")
    }

    var cargando by remember { mutableStateOf(true) }
    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(0) }

    LaunchedEffect(usuario.id, intento) {
        cargando = true
        seleccion = emptySet()

        val resultado = peticion {
            RetrofitClient.api.obtenerSnapshot(it)
        }

        snapshot = resultado.datos

        if (!resultado.exito) {
            mensaje = resultado.mensaje
        }

        cargando = false
    }

    val personas = snapshot?.usuario.orEmpty()
        .filter { it.rol == "empleado" }
        .associateBy { it.id }

    val asistencias = snapshot?.asistencia.orEmpty()
        .filter {
            it.estanciaId == usuario.estancia_id &&
                    it.usuarioId in personas &&
                    (
                            fechaLocal(it.inicioProgramado) == fechaActual() ||
                                    fechaLocal(it.finProgramado) == fechaActual()
                            ) &&
                    it.estatusEntrada != "ausente" &&
                    if (tipo == "entrada") {
                        it.entrada == null
                    } else {
                        it.entrada != null && it.salida == null
                    }
        }
        .sortedBy { personas[it.usuarioId]?.nombre }

    //
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Asistencia grupal",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = tipo == "entrada",
                enabled = !guardando,
                onClick = {
                    tipo = "entrada"
                    seleccion = emptySet()
                },
                label = { Text("Entrada") }
            )

            FilterChip(
                selected = tipo == "salida",
                enabled = !guardando,
                onClick = {
                    tipo = "salida"
                    seleccion = emptySet()
                },
                label = { Text("Salida") }
            )
        }

        if (cargando) {
            CircularProgressIndicator()
        } else {
            if (asistencias.isEmpty()) {
                Text("No hay asistencias disponibles.")
            } else {
                TextButton(
                    enabled = !guardando,
                    onClick = {
                        seleccion = if (
                            seleccion.size == asistencias.size
                        ) {
                            emptySet()
                        } else {
                            asistencias.map { it.id }.toSet()
                        }
                    }
                ) {
                    Text(
                        if (seleccion.size == asistencias.size)
                            "Deseleccionar todos"
                        else "Seleccionar todos"
                    )
                }

                asistencias.forEach { asistencia ->
                    val persona = personas[asistencia.usuarioId]

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = asistencia.id in seleccion,
                                enabled = !guardando,
                                onCheckedChange = { marcado ->
                                    seleccion = if (marcado) {
                                        seleccion + asistencia.id
                                    } else {
                                        seleccion - asistencia.id
                                    }
                                }
                            )

                            Column {
                                Text(
                                    "${persona?.nombre.orEmpty()} " +
                                            persona?.apellido.orEmpty(),
                                    fontWeight = FontWeight.Bold
                                )

                                Text(asistencia.nombreTurno)

                                Text(
                                    formatearFechaHora(
                                        asistencia.inicioProgramado
                                    ),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
            //
            Button(
                enabled = seleccion.isNotEmpty() && !guardando,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    guardando = true

                    scope.launch {
                        try {
                            val fecha = Instant.now().toString()

                            var exitosas = 0
                            var fallidas = 0

                            for (id in seleccion) {
                                val resultado = peticion { token ->
                                    RetrofitClient.api.registrarMarcaManual(
                                        token,
                                        id,
                                        mapOf(
                                            "operacion" to "registrar_marcas",
                                            tipo to fecha
                                        )
                                    )
                                }

                                if (resultado.exito) {
                                    exitosas++
                                } else {
                                    fallidas++
                                }
                            }

                            mensaje = "Registradas: $exitosas. " +
                                    "Fallidas: $fallidas."

                            seleccion = emptySet()
                            intento++

                        } finally {
                            guardando = false
                        }
                    }
                }
            ) {
                Text(
                    if (guardando) "Registrando..."
                    else "Registrar $tipo (${seleccion.size})"
                )
            }

            TextButton(
                enabled = !guardando,
                onClick = { intento++ }
            ) {
                Text("Actualizar")
            }
        }

        if (mensaje.isNotBlank()) {
            Text(mensaje)
        }
    }
}