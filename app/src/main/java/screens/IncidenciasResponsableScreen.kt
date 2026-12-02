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
import com.example.staffnest.model.IncidenteAlta
import com.example.staffnest.model.IncidenteEstado
import com.example.staffnest.model.OpcionCatalogo
import com.example.staffnest.model.PersonalApi
import com.example.staffnest.model.SolicitudResolucion
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.consultarPaginas
import com.example.staffnest.network.formatearFechaHora
import com.example.staffnest.network.nombreCatalogo
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberConsulta
import com.example.staffnest.network.rememberDatosPersonal
import kotlinx.coroutines.launch

@Composable
fun IncidenciasResponsable(
    permisos: Set<String> = emptySet()
) {
    val responsable = SesionActual.usuario?.rol == "responsable"

    val verIncidentes = responsable || "incidente.ver" in permisos
    val verSolicitudes = responsable || "solicitud.ver" in permisos

    var seccion by rememberSaveable {
        mutableStateOf(
            if (verIncidentes) "Incidencias" else "Solicitudes"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text(
            "Gestión operativa",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (verIncidentes) {
                Button(
                    onClick = { seccion = "Incidencias" },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Incidencias")
                }
            }

            if (verSolicitudes) {
                Button(
                    onClick = { seccion = "Solicitudes" },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Solicitudes")
                }
            }

            if (responsable) {
                Button(
                    onClick = { seccion = "Ausencias" },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ausencias")
                }
            }
        }

        when {
            seccion == "Incidencias" && verIncidentes -> {
                GestionIncidentes(
                    crear = responsable || "incidente.crear" in permisos,
                    gestionar = responsable || "incidente.gestionar" in permisos,
                    verPersonal = responsable || "personal.ver" in permisos
                )
            }

            seccion == "Solicitudes" && verSolicitudes -> {
                GestionSolicitudes(
                    resolver = responsable || "solicitud.resolver" in permisos,
                    responsable = responsable,
                    verPersonal = responsable || "personal.ver" in permisos
                )
            }

            seccion == "Ausencias" && responsable -> {
                GestionAusencias()
            }
        }
    }
}

@Composable
fun GestionIncidentes(
    crear: Boolean,
    gestionar: Boolean,
    verPersonal: Boolean
) {
    val incidentes = rememberConsulta {
        consultarPaginas(RetrofitClient.api::obtenerIncidentes)
    }

    val tipos = rememberConsulta {
        peticion { token ->
            RetrofitClient.api.obtenerTiposIncidente(token)
        }
    }

    val datosPersonal = rememberDatosPersonal(verPersonal)

    val empleados = datosPersonal.personal.orEmpty()

    val scope = rememberCoroutineScope()

    var mostrarAlta by rememberSaveable { mutableStateOf(false) }
    var seleccionado by rememberSaveable { mutableStateOf<String?>(null) }
    var resolucion by rememberSaveable { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    if (crear) {
        ContenidoConsulta(tipos) { catalogo ->
            if (mostrarAlta) {
                FormularioIncidente(
                    tipos = catalogo,
                    empleados = empleados.filter {
                        it.estatus != "baja" && it.estatus != "transferido"
                    },
                    cancelar = { mostrarAlta = false },
                    completar = {
                        mostrarAlta = false
                        incidentes.reintentar()
                    }
                )
            } else {
                Button(onClick = { mostrarAlta = true }) {
                    Text("Registrar incidencia")
                }
            }
        }
    }

    ContenidoConsulta(incidentes) { lista ->
        if (lista.isEmpty()) {
            Text("No hay incidencias registradas.")
        }

        lista.forEach { incidente ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        incidente.titulo,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    val tipo = tipos.datos.orEmpty().find {
                        it.id == incidente.tipoIncidenteId
                    }

                    tipo?.let {
                        Text(nombreCatalogo(it.nombre))
                    }

                    Text(incidente.descripcion)

                    incidente.usuarioReportadoId?.let { id ->
                        val empleado = empleados.find { it.id == id }

                        Text(
                            "Personal: " + (empleado?.let {
                                "${it.nombre} ${it.apellido}"
                            } ?: "#$id")
                        )
                    }

                    Text(formatearFechaHora(incidente.creadoEn))

                    Text(
                        "Estado: ${nombreCatalogo(incidente.estatus ?: "Sin estado")}"
                    )

                    incidente.resolucion?.let {
                        Text("Resolución: $it")
                    }

                    if (gestionar && incidente.estatus !in
                        listOf("resuelto", "descartado")
                    ) {
                        if (seleccionado == incidente.id) {
                            OutlinedTextField(
                                value = resolucion,
                                onValueChange = { resolucion = it },
                                label = { Text("Resolución") },
                                enabled = !guardando,
                                modifier = Modifier.fillMaxWidth()
                            )

                            listOf(
                                "en_revision" to "En revisión",
                                "resuelto" to "Resolver",
                                "descartado" to "Descartar"
                            ).forEach { (estado, etiqueta) ->
                                Button(
                                    enabled = !guardando &&
                                            (estado == "en_revision" ||
                                                    resolucion.isNotBlank()),
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        guardando = true
                                        mensaje = ""

                                        scope.launch {
                                            try {
                                                val resultado = peticion { token ->
                                                    RetrofitClient.api.cambiarEstadoIncidente(
                                                        token,
                                                        incidente.id,
                                                        IncidenteEstado(
                                                            estado,
                                                            if (estado == "en_revision")
                                                                null
                                                            else resolucion.trim()
                                                        )
                                                    )
                                                }

                                                if (resultado.exito) {
                                                    seleccionado = null
                                                    resolucion = ""
                                                    incidentes.reintentar()
                                                } else {
                                                    mensaje = resultado.mensaje
                                                }
                                            } finally {
                                                guardando = false
                                            }
                                        }
                                    }
                                ) {
                                    Text(etiqueta)
                                }
                            }

                            TextButton(
                                enabled = !guardando,
                                onClick = { seleccionado = null }
                            ) {
                                Text("Cancelar")
                            }
                        } else {
                            TextButton(
                                enabled = !guardando,
                                onClick = {
                                    seleccionado = incidente.id
                                    resolucion = ""
                                }
                            ) {
                                Text("Gestionar")
                            }
                        }
                    }
                }
            }
        }
    }

    if (mensaje.isNotBlank()) {
        Text(mensaje, color = MaterialTheme.colorScheme.error)
    }
}

@Composable
fun FormularioIncidente(
    tipos: List<OpcionCatalogo>,
    empleados: List<PersonalApi>,
    cancelar: () -> Unit,
    completar: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var tipoId by rememberSaveable { mutableStateOf<Int?>(null) }
    var empleadoId by rememberSaveable { mutableStateOf<Int?>(null) }
    val empleado = empleados.find { it.id == empleadoId }
    var titulo by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }

    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    val tipo = tipos.find { it.id == tipoId }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SelectorPersonal(
                titulo = tipo?.nombre ?: "Tipo de incidencia",
                opciones = tipos.map { it.nombre },
                habilitado = !guardando,
                seleccionar = { nombre ->
                    tipoId = tipos.find { it.nombre == nombre }?.id
                }
            )

            if (empleados.isNotEmpty()) {
                SelectorPersonal(
                    titulo = empleado?.let {
                        "${it.nombre} ${it.apellido}"
                    } ?: "Personal asociado (opcional)",
                    opciones = listOf("Sin personal asociado") +
                            empleados.map {
                                "${it.id} - ${it.nombre} ${it.apellido}"
                            },
                    habilitado = !guardando,
                    seleccionar = {
                        empleadoId = it.substringBefore(" - ").toIntOrNull()
                    }
                )
            }

            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título") },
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
                        tipoId != null &&
                        titulo.isNotBlank() &&
                        descripcion.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val id = tipoId ?: return@Button

                    guardando = true
                    mensaje = ""

                    scope.launch {
                        try {
                            val resultado = peticion { token ->
                                RetrofitClient.api.crearIncidente(
                                    token,
                                    IncidenteAlta(
                                        id,
                                        titulo.trim(),
                                        descripcion.trim(),
                                        usuarioReportadoId = empleadoId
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
            ) {
                Text(
                    if (guardando) "Guardando..."
                    else "Guardar incidencia"
                )
            }

            TextButton(
                enabled = !guardando,
                onClick = cancelar
            ) {
                Text("Cancelar")
            }

            if (mensaje.isNotBlank()) {
                Text(mensaje, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun GestionSolicitudes(
    resolver: Boolean,
    responsable: Boolean,
    verPersonal: Boolean
) {
    val solicitudes = rememberConsulta {
        consultarPaginas(RetrofitClient.api::obtenerSolicitudes)
    }

    val tipos = rememberConsulta {
        peticion { token ->
            RetrofitClient.api.obtenerTiposSolicitud(token)
        }
    }

    val personal = rememberDatosPersonal(verPersonal)
    val scope = rememberCoroutineScope()

    var seleccionado by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var comentario by rememberSaveable { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    ContenidoConsulta(solicitudes) { lista ->
        if (lista.isEmpty()) {
            Text("No hay solicitudes registradas")
        }

        lista.forEach { solicitud ->
            val empleado = personal.personal.orEmpty().find {
                it.id == solicitud.usuarioId
            }

            TarjetaSolicitud(
                solicitud = solicitud,
                tipos = tipos.datos.orEmpty(),
                empleado = empleado?.let {
                    "${it.nombre} ${it.apellido}"
                } ?: "Usuario ${solicitud.usuarioId}"
            )

            val tipo = tipos.datos.orEmpty().find {
                it.id == solicitud.tipoSolicitudId
            }?.nombre

            val puedeResolver = resolver && (
                    responsable || tipo in listOf(
                        "salida_anticipada",
                        "aclaracion_retraso",
                        "cambio_turno"
                    )
                    )

            if (puedeResolver && solicitud.estatus == "pendiente") {
                if (seleccionado == solicitud.id) {
                    OutlinedTextField(
                        value = comentario,
                        onValueChange = { comentario = it },
                        label = { Text("Comentario de resolución") },
                        enabled = !guardando,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            true to "Aprobar",
                            false to "Rechazar"
                        ).forEach { (aprobar, etiqueta) ->
                            Button(
                                enabled = !guardando &&
                                        comentario.isNotBlank(),
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    guardando = true
                                    mensaje = ""

                                    scope.launch {
                                        try {
                                            val datos = SolicitudResolucion(
                                                comentario.trim()
                                            )

                                            val resultado = peticion { token ->
                                                if (aprobar) {
                                                    RetrofitClient.api.aprobarSolicitud(
                                                        token, solicitud.id, datos
                                                    )
                                                } else {
                                                    RetrofitClient.api.rechazarSolicitud(
                                                        token, solicitud.id, datos
                                                    )
                                                }
                                            }

                                            if (resultado.exito) {
                                                seleccionado = null
                                                comentario = ""
                                                solicitudes.reintentar()
                                            } else {
                                                mensaje = resultado.mensaje
                                            }
                                        } finally {
                                            guardando = false
                                        }
                                    }
                                }
                            ) {
                                Text(etiqueta)
                            }
                        }
                    }

                    TextButton(
                        enabled = !guardando,
                        onClick = { seleccionado = null }
                    ) {
                        Text("Cancelar")
                    }
                } else {
                    TextButton(
                        enabled = !guardando,
                        onClick = {
                            seleccionado = solicitud.id
                            comentario = ""
                        }
                    ) {
                        Text("Resolver solicitud")
                    }
                }
            }
        }
    }

    if (mensaje.isNotBlank()) {
        Text(mensaje, color = MaterialTheme.colorScheme.error)
    }
}