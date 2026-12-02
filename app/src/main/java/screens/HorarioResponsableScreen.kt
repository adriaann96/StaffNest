package com.example.staffnest.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.AsistenciaAlta
import com.example.staffnest.model.PersonalApi
import com.example.staffnest.model.TurnoAlta
import com.example.staffnest.model.TurnoApi
import com.example.staffnest.model.UsuarioEdicion
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberDatosPersonal
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/*data class TurnoResponsable(
    val nombre: String,
    val horaInicio: String,
    val horaFin: String,
    val toleranciaInicio: Int,
    val toleranciaFin: Int
)

data class HorarioPersonalResponsable(
    val id: Int,
    val nombre: String,
    val sala: String,
    val turno: String
)*/

@Composable
fun HorariosResponsable(permisos: Set<String> = emptySet()) {
    val usuario = SesionActual.usuario ?: return
    val responsable = usuario.rol == "responsable"

    val ver = responsable || "turno_template.ver" in permisos
    val crear = responsable || "turno_template.crear" in permisos
    val editar = responsable || "turno_template.editar" in permisos
    val eliminar = responsable || "turno_template.eliminar" in permisos
    val programar = responsable || "asistencia.crear" in permisos
    val asignar = responsable || "usuario.modificar" in permisos
    val verPersonal = responsable || "personal.ver" in permisos

    if (!ver) {
        Text("Acceso no autorizado.")
        return
    }

    val datosPersonal = rememberDatosPersonal(verPersonal)

    var turnos by remember { mutableStateOf<List<TurnoApi>?>(null) }
    var mensaje by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(0) }

    var mostrarAlta by rememberSaveable { mutableStateOf(false) }
    var turnoId by rememberSaveable { mutableStateOf<Int?>(null) }
    var empleadoId by rememberSaveable { mutableStateOf<Int?>(null) }

    val turnoSeleccionado = turnos?.firstOrNull { it.id == turnoId }
    val empleadoSeleccionado = datosPersonal.personal?.firstOrNull { it.id == empleadoId }

    LaunchedEffect(intento) {
        turnos = null
        mensaje = ""

        val resultado = peticion { token ->
            RetrofitClient.api.obtenerTurnos(token)
        }

        if (resultado.exito && resultado.datos != null) {
            turnos = resultado.datos
        } else {
            mensaje = resultado.mensaje.ifBlank {
                "No fue posible consultar los turnos."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Horarios", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        when {
            mostrarAlta && crear -> {
                FormularioTurno(
                    turno = null,
                    puedeEliminar = false,
                    cancelar = { mostrarAlta = false },
                    completar = {
                        mostrarAlta = false
                        intento++
                    }
                )
            }

            turnoSeleccionado != null && editar -> {
                FormularioTurno(
                    turno = turnoSeleccionado,
                    puedeEliminar = eliminar,
                    cancelar = { turnoId = null },
                    completar = {
                        turnoId = null
                        intento++
                        datosPersonal.reintentar()
                    }
                )
            }

            empleadoSeleccionado != null && (programar || asignar) -> {
                FormularioProgramacion(
                    empleado = empleadoSeleccionado,
                    turnos = turnos.orEmpty(),
                    programar = programar,
                    asignar = asignar,
                    cancelar = { empleadoId = null },
                    completar = {
                        empleadoId = null
                        datosPersonal.reintentar()
                    }
                )
            }

            turnos == null -> {
                if (mensaje.isBlank()) {
                    CircularProgressIndicator()
                } else {
                    Text(mensaje)
                    Button(onClick = { intento++ }) {
                        Text("Reintentar")
                    }
                }
            }

            else -> {
                Text(
                    "Turnos disponibles",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                if (crear) {
                    Button(onClick = { mostrarAlta = true }) {
                        Text("Agregar turno")
                    }
                }

                if (turnos.isNullOrEmpty()) {
                    Text("No hay turnos registrados")
                }

                turnos.orEmpty().forEach { turno ->
                    TarjetaTurno(
                        turno = turno,
                        puedeEditar = editar,
                        editar = { turnoId = turno.id }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (verPersonal) {
                    Text(
                        "Personal",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (datosPersonal.cargando) {
                        CircularProgressIndicator()
                    }

                    if (datosPersonal.mensaje.isNotBlank()) {
                        Text(datosPersonal.mensaje)
                        Button(onClick = datosPersonal.reintentar) {
                            Text("Reintentar")
                        }
                    }

                    datosPersonal.personal.orEmpty()
                        .filter {
                            it.rol in listOf("empleado", "asistente") &&
                                    it.estatus == "activo"
                        }
                        .forEach { empleado ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        "${empleado.nombre} ${empleado.apellido}",
                                        fontWeight = FontWeight.Bold
                                    )

                                    val predeterminado = turnos?.firstOrNull {
                                        it.id == empleado.turno_default_id
                                    }

                                    Text(
                                        "Turno predeterminado: " +
                                                (predeterminado?.nombre ?: "Sin asignar")
                                    )

                                    if (programar || asignar) {
                                        TextButton(
                                            onClick = { empleadoId = empleado.id }
                                        ) {
                                            Text("Asignar horario")
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                }
            }
        }

        if (
            responsable || "daily_task_set.ver" in permisos
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            TareasDiarias(permisos = permisos)
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun TarjetaTurno(
    turno: TurnoApi,
    puedeEditar: Boolean,
    editar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                turno.nombre,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text("${turno.horaInicio} - ${turno.horaFin}")
            Text("Tolerancia entrada: ${turno.toleranciaInicio} min")
            Text("Tolerancia salida: ${turno.toleranciaFin} min")

            if (puedeEditar) {
                TextButton(onClick = editar) {
                    Text("Editar turno")
                }
            }
        }
    }
}

@Composable
fun FormularioTurno(
    turno: TurnoApi?,
    puedeEliminar: Boolean,
    cancelar: () -> Unit,
    completar: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var nombre by rememberSaveable(turno?.id) {
        mutableStateOf(turno?.nombre ?: "")
    }
    var inicio by rememberSaveable(turno?.id) {
        mutableStateOf(turno?.horaInicio ?: "08:00")
    }
    var fin by rememberSaveable(turno?.id) {
        mutableStateOf(turno?.horaFin ?: "16:00")
    }
    var toleranciaInicio by rememberSaveable(turno?.id) {
        mutableStateOf(turno?.toleranciaInicio?.toString() ?: "10")
    }
    var toleranciaFin by rememberSaveable(turno?.id) {
        mutableStateOf(turno?.toleranciaFin?.toString() ?: "10")
    }

    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var confirmar by rememberSaveable { mutableStateOf(false) }

    Text(
        if (turno == null) "Agregar turno" else "Editar turno",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )

    OutlinedTextField(
        value = nombre,
        onValueChange = { nombre = it },
        label = { Text("Nombre") },
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = inicio,
        onValueChange = { inicio = it },
        label = { Text("Hora de inicio (HH:mm)") },
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = fin,
        onValueChange = { fin = it },
        label = { Text("Hora de fin (HH:mm)") },
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = toleranciaInicio,
        onValueChange = { toleranciaInicio = it },
        label = { Text("Tolerancia de entrada (min)") },
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = toleranciaFin,
        onValueChange = { toleranciaFin = it },
        label = { Text("Tolerancia de salida (min)") },
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth()
    )

    if (mensaje.isNotBlank()) {
        Text(mensaje, color = MaterialTheme.colorScheme.error)
    }

    Button(
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            val horaInicio = runCatching { LocalTime.parse(inicio) }.getOrNull()
            val horaFin = runCatching { LocalTime.parse(fin) }.getOrNull()
            val minutosInicio = toleranciaInicio.toIntOrNull()
            val minutosFin = toleranciaFin.toIntOrNull()

            if (nombre.isBlank() || horaInicio == null || horaFin == null ||
                horaInicio == horaFin || minutosInicio == null ||
                minutosFin == null || minutosInicio < 0 || minutosFin < 0
            ) {
                mensaje = "Verifica los datos del turno."
            } else {
                guardando = true
                mensaje = ""

                scope.launch {
                    try {
                        val datos = TurnoAlta(
                            nombre.trim(),
                            horaInicio.toString(),
                            horaFin.toString(),
                            minutosInicio,
                            minutosFin
                        )

                        val resultado = peticion { token ->
                            if (turno == null) {
                                RetrofitClient.api.crearTurno(token, datos)
                            } else {
                                RetrofitClient.api.editarTurno(token, turno.id, datos)
                            }
                        }

                        if (resultado.exito) completar()
                        else mensaje = resultado.mensaje
                    } finally {
                        guardando = false
                    }
                }
            }
        }
    ) {
        Text(if (guardando) "Guardando..." else "Guardar")
    }

    if (turno != null && puedeEliminar) {
        TextButton(
            enabled = !guardando,
            onClick = { confirmar = true }
        ) {
            Text("Eliminar turno", color = MaterialTheme.colorScheme.error)
        }
    }

    TextButton(onClick = cancelar, enabled = !guardando) {
        Text("Cancelar")
    }

    if (confirmar && turno != null && puedeEliminar) {
        AlertDialog(
            onDismissRequest = { if (!guardando) confirmar = false },
            title = { Text("Eliminar turno") },
            text = {
                Text("Se eliminará la plantilla y sus asignaciones.")
            },
            confirmButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = {
                        guardando = true

                        scope.launch {
                            try {
                                val resultado = peticion { token ->
                                    RetrofitClient.api.eliminarTurno(token, turno.id)
                                }

                                if (resultado.exito) completar()
                                else mensaje = resultado.mensaje

                                confirmar = false
                            } finally {
                                guardando = false
                            }
                        }
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = { confirmar = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun FormularioProgramacion(
    empleado: PersonalApi,
    turnos: List<TurnoApi>,
    programar: Boolean,
    asignar: Boolean,
    cancelar: () -> Unit,
    completar: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var turnoId by rememberSaveable(empleado.id) {
        mutableStateOf(empleado.turno_default_id)
    }

    var fecha by rememberSaveable {
        mutableStateOf(
            LocalDate.now(ZoneId.of("America/Monterrey")).toString()
        )
    }

    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    Text("Asignar horario", fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text("${empleado.nombre} ${empleado.apellido}")

    val turno = turnos.firstOrNull { it.id == turnoId }

    SelectorPersonal(
        titulo = turno?.nombre ?: "Seleccionar turno",
        opciones = turnos.map { "${it.id} - ${it.nombre}" },
        habilitado = !guardando,
        seleccionar = { opcion ->
            turnoId = opcion.substringBefore(" - ").toIntOrNull()
        }
    )

    if (programar) {
        OutlinedTextField(
            value = fecha,
            onValueChange = { fecha = it },
            label = { Text("Fecha (AAAA-MM-DD)") },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            enabled = !guardando && turno != null,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val fechaValida = runCatching {
                    LocalDate.parse(fecha)
                }.getOrNull()

                if (fechaValida == null) {
                    mensaje = "Ingresa una fecha válida."
                } else if (turno != null) {
                    guardando = true

                    scope.launch {
                        try {
                            val resultado = peticion { token ->
                                RetrofitClient.api.programarAsistencia(
                                    token,
                                    AsistenciaAlta(
                                        empleado.id,
                                        fechaValida.toString(),
                                        turno.id
                                    )
                                )
                            }

                            mensaje = if (resultado.exito) {
                                "Asistencia programada correctamente."
                            } else resultado.mensaje
                        } finally {
                            guardando = false
                        }
                    }
                }
            }
        ) {
            Text("Programar asistencia")
        }
    }

    if (asignar) {
        Button(
            enabled = !guardando && turno != null,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (turno != null) {
                    guardando = true

                    scope.launch {
                        try {
                            val resultado = peticion { token ->
                                RetrofitClient.api.editarUsuario(
                                    token,
                                    empleado.id,
                                    UsuarioEdicion(turno_template_id = turno.id)
                                )
                            }

                            if (resultado.exito) completar()
                            else mensaje = resultado.mensaje
                        } finally {
                            guardando = false
                        }
                    }
                }
            }
        ) {
            Text("Guardar turno predeterminado")
        }
    }

    if (mensaje.isNotBlank()) {
        Text(mensaje)
    }

    TextButton(onClick = cancelar, enabled = !guardando) {
        Text("Regresar")
    }
}