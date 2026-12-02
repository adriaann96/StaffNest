package com.example.staffnest.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.ConjuntoDiarioAlta
import com.example.staffnest.model.TareaAlta
import com.example.staffnest.model.TareaApi
import com.example.staffnest.model.TareaCompletado
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.fechaActual
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberConsulta
import kotlinx.coroutines.launch

@Composable
fun TareasDiarias(
    permisos: Set<String> = emptySet()
) {
    val usuario = SesionActual.usuario ?: return
    val responsable = usuario.rol == "responsable"

    val crearConjunto =
        responsable || "daily_task_set.crear" in permisos

    val crearTareas =
        responsable || "task.crear" in permisos

    val eliminarTareas =
        responsable || "task.eliminar" in permisos

    val consulta = rememberConsulta {
        peticion { token ->
            RetrofitClient.api.obtenerConjuntoDiario(
                token, fechaActual().toString()
            )
        }
    }

    val scope = rememberCoroutineScope()

    var nombre by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var mostrarAlta by rememberSaveable { mutableStateOf(false) }

    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Actividades de hoy",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        when {
            consulta.cargando -> CircularProgressIndicator()

            consulta.datos == null -> {
                if (consulta.mensaje.startsWith("Contenido no encontrado.")) {
                    Text("No hay actividades programadas para hoy.")

                    if (crearConjunto) {
                        Button(
                            enabled = !guardando,
                            onClick = {
                                guardando = true
                                mensaje = ""

                                scope.launch {
                                    try {
                                        val resultado = peticion { token ->
                                            RetrofitClient.api.crearConjuntoDiario(
                                                token,
                                                ConjuntoDiarioAlta(
                                                    fechaActual().toString(),
                                                    "Actividades del día"
                                                )
                                            )
                                        }

                                        if (resultado.exito) {
                                            consulta.reintentar()
                                        } else {
                                            mensaje = resultado.mensaje
                                        }
                                    } finally {
                                        guardando = false
                                    }
                                }
                            }
                        ) {
                            Text("Crear actividades de hoy")
                        }
                    }
                } else {
                    Text(consulta.mensaje)
                }
            }

            else -> {
                val conjunto = consulta.datos

                Text(
                    conjunto.titulo ?: "Actividades generales",
                    fontWeight = FontWeight.Bold
                )

                conjunto.texto?.let { Text(it) }

                if (conjunto.tareas.isEmpty()) {
                    Text("No hay tareas registradas.")
                }

                Text(
                    "Completadas: " +
                            "${conjunto.tareas.count { it.completado }}" +
                            "/${conjunto.tareas.size}"
                )

                conjunto.tareas.sortedBy { it.orden }.forEach { tarea ->
                    TarjetaTarea(
                        tarea = tarea,
                        puedeEliminar = eliminarTareas,
                        actualizar = consulta.reintentar
                    )
                }

                if (crearTareas) {
                    if (mostrarAlta) {
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre de actividad") },
                            enabled = !guardando,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = descripcion,
                            onValueChange = { descripcion = it },
                            label = { Text("Descripción") },
                            enabled = !guardando,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            enabled = !guardando &&
                                    nombre.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                guardando = true
                                mensaje = ""

                                scope.launch {
                                    try {
                                        val resultado = peticion { token ->
                                            RetrofitClient.api.crearTarea(
                                                token,
                                                TareaAlta(
                                                    conjunto.id,
                                                    nombre.trim(),
                                                    descripcion.trim()
                                                        .ifBlank { null }
                                                )
                                            )
                                        }

                                        if (resultado.exito) {
                                            nombre = ""
                                            descripcion = ""
                                            mostrarAlta = false
                                            consulta.reintentar()
                                        } else {
                                            mensaje = resultado.mensaje
                                        }
                                    } finally {
                                        guardando = false
                                    }
                                }
                            }
                        ) {
                            Text("Guardar actividad")
                        }

                        TextButton(
                            enabled = !guardando,
                            onClick = { mostrarAlta = false }
                        ) {
                            Text("Cancelar")
                        }
                    } else {
                        Button(
                            onClick = { mostrarAlta = true }
                        ) {
                            Text("Agregar actividad")
                        }
                    }
                }
            }
        }

        if (mensaje.isNotBlank()) {
            Text(mensaje, color = MaterialTheme.colorScheme.error)
        }

        TextButton(
            enabled = !guardando && !consulta.cargando,
            onClick = consulta.reintentar
        ) {
            Text("Actualizar actividades")
        }
    }
}

@Composable
fun TareasAsistencia(asistenciaId: Int) {
    val consulta = rememberConsulta {
        peticion { token ->
            RetrofitClient.api.obtenerTareasAsistencia(
                token, asistenciaId
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "Actividades asignadas",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        ContenidoConsulta(consulta) { tareas ->
            if (tareas.isEmpty()) {
                Text("No hay actividades asignadas al turno.")
            }

            tareas.sortedBy { it.orden }.forEach { tarea ->
                TarjetaTarea(
                    tarea = tarea,
                    puedeEliminar = false,
                    actualizar = consulta.reintentar
                )
            }
        }
    }
}

@Composable
fun TarjetaTarea(
    tarea: TareaApi,
    puedeEliminar: Boolean,
    actualizar: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var guardando by remember(tarea.id) {
        mutableStateOf(false)
    }

    var mensaje by remember(tarea.id) {
        mutableStateOf("")
    }

    var confirmarEliminar by remember(tarea.id) {
        mutableStateOf(false)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = tarea.completado,
                    enabled = !guardando,
                    onCheckedChange = { completado ->
                        guardando = true
                        mensaje = ""

                        scope.launch {
                            try {
                                val resultado = peticion { token ->
                                    RetrofitClient.api.cambiarCompletado(
                                        token,
                                        tarea.id,
                                        TareaCompletado(completado)
                                    )
                                }

                                if (resultado.exito) {
                                    actualizar()
                                } else {
                                    mensaje = resultado.mensaje
                                }
                            } finally {
                                guardando = false
                            }
                        }
                    }
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        tarea.nombre,
                        fontWeight = FontWeight.Bold
                    )

                    tarea.descripcion?.let {
                        Text(it, fontSize = 14.sp)
                    }
                }
            }

            if (puedeEliminar) {
                TextButton(
                    enabled = !guardando,
                    onClick = { confirmarEliminar = true }
                ) {
                    Text("Eliminar")
                }
            }

            if (mensaje.isNotBlank()) {
                Text(mensaje, color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("Eliminar actividad") },
            text = { Text("¿Deseas eliminar ${tarea.nombre}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarEliminar = false
                        guardando = true

                        scope.launch {
                            try {
                                val resultado = peticion { token ->
                                    RetrofitClient.api.eliminarTarea(
                                        token, tarea.id
                                    )
                                }

                                if (resultado.exito) {
                                    actualizar()
                                } else {
                                    mensaje = resultado.mensaje
                                }
                            } finally {
                                guardando = false
                            }
                        }
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmarEliminar = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}