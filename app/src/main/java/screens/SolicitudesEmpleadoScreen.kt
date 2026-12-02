/*package com.example.staffnest.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun solicitudesempleado() {
    var tipoSolicitud by remember {
        mutableStateOf("")
    }
    var fecha by remember {
        mutableStateOf("")
    }
    var fechaFin by remember {
        mutableStateOf("")
    }
    var horaSalida by remember {
        mutableStateOf("")
    }
    var motivo by remember {
        mutableStateOf("")
    }
    var mensaje by remember {
        mutableStateOf("")
    }
    val finTurno =
        "16:00"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
            .verticalScroll(
                rememberScrollState()
            )
            .padding(20.dp)
    ) {

        Text(
            text = "Solicitudes",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color =
                MaterialTheme.colorScheme.onBackground
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Text(
            text = "¿Qué deseas solicitar?",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color =
                MaterialTheme.colorScheme.onBackground
        )

        Spacer(
            modifier = Modifier.height(15.dp)
        )

        tarjetasolicitud(
            titulo = "Salida anticipada",
            descripcion =
                "Solicita salir antes de tu horario programado."
        ) {
            tipoSolicitud = "salida_anticipada"
            fecha = ""
            fechaFin = ""
            horaSalida = ""
            motivo = ""
            mensaje = ""
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        tarjetasolicitud(
            titulo = "Aclaración de retraso",
            descripcion =
                "Explica el motivo de un retraso registrado."
        ) {
            tipoSolicitud = "aclaracion_retraso"
            fecha = ""
            fechaFin = ""
            horaSalida = ""
            motivo = ""
            mensaje = ""
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        tarjetasolicitud(
            titulo = "Cambio de turno",
            descripcion =
                "Solicita un cambio en tu turno asignado."
        ) {
            tipoSolicitud = "cambio_turno"
            fecha = ""
            fechaFin = ""
            horaSalida = ""
            motivo = ""
            mensaje = ""
        }


        Spacer(
            modifier = Modifier.height(12.dp)
        )


        tarjetasolicitud(
            titulo = "Vacaciones",
            descripcion =
                "Solicita uno o varios días de vacaciones."
        ) {

            tipoSolicitud = "vacaciones"

            fecha = ""
            fechaFin = ""
            horaSalida = ""
            motivo = ""
            mensaje = ""
        }


        Spacer(
            modifier = Modifier.height(12.dp)
        )


        tarjetasolicitud(
            titulo = "Permiso",
            descripcion =
                "Solicita autorización para faltar un día."
        ) {

            tipoSolicitud = "permiso"

            fecha = ""
            fechaFin = ""
            horaSalida = ""
            motivo = ""
            mensaje = ""
        }


        if (tipoSolicitud != "") {

            Spacer(
                modifier = Modifier.height(25.dp)
            )


            formulariosolicitud(
                tipoSolicitud = tipoSolicitud,

                fecha = fecha,

                cambiarFecha = {
                    fecha = it
                    mensaje = ""
                },

                fechaFin = fechaFin,

                cambiarFechaFin = {
                    fechaFin = it
                    mensaje = ""
                },

                horaSalida = horaSalida,

                cambiarHoraSalida = {
                    horaSalida = it
                    mensaje = ""
                },

                motivo = motivo,

                cambiarMotivo = {
                    motivo = it
                    mensaje = ""
                },

                finTurno = finTurno,

                enviar = {

                    if (
                        fecha.isBlank()
                    ) {

                        mensaje =
                            "Falta seleccionar la fecha"

                    } else if (
                        tipoSolicitud == "vacaciones"
                        && fechaFin.isBlank()
                    ) {

                        mensaje =
                            "Falta seleccionar la fecha final"

                    } else if (
                        tipoSolicitud == "vacaciones"
                        && !fechavalida(
                            fechaInicio = fecha,
                            fechaFin = fechaFin
                        )
                    ) {

                        mensaje =
                            "La fecha final no puede ser anterior a la fecha de inicio"

                    } else if (
                        tipoSolicitud == "salida_anticipada"
                        && horaSalida.isBlank()
                    ) {

                        mensaje =
                            "Falta seleccionar la hora de salida"

                    } else if (
                        tipoSolicitud == "salida_anticipada"
                        && !horavalida(
                            horaSalida = horaSalida,
                            finTurno = finTurno
                        )
                    ) {

                        mensaje =
                            "La hora solicitada debe ser anterior a tu hora de salida programada ($finTurno)"

                    } else if (
                        motivo.isBlank()
                    ) {

                        mensaje =
                            "Falta ingresar el motivo"

                    } else {

                        mensaje =
                            "Solicitud enviada a Presidencia"
                    }
                }
            )


            if (
                mensaje != ""
            ) {

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )


                Text(
                    text = mensaje,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        MaterialTheme.colorScheme.primary
                )
            }
        }


        Spacer(
            modifier = Modifier.height(30.dp)
        )


        Text(
            text = "Mis solicitudes",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color =
                MaterialTheme.colorScheme.onBackground
        )


        Spacer(
            modifier = Modifier.height(15.dp)
        )


        solicitudguardada(
            tipo = "Vacaciones",
            fecha =
                "15/12/2026 - 20/12/2026",
            estado = "Pendiente",
            motivo =
                "Viaje familiar.",
            comentario = ""
        )


        Spacer(
            modifier = Modifier.height(12.dp)
        )


        solicitudguardada(
            tipo = "Salida anticipada",
            fecha =
                "23/11/2026 - 14:00",
            estado = "Aprobada",
            motivo =
                "Cita personal.",
            comentario =
                "Solicitud autorizada."
        )


        Spacer(
            modifier = Modifier.height(12.dp)
        )


        solicitudguardada(
            tipo = "Permiso",
            fecha =
                "28/11/2026",
            estado = "Rechazada",
            motivo =
                "Compromiso personal.",
            comentario =
                "No es posible autorizar el permiso en esa fecha."
        )


        Spacer(
            modifier = Modifier.height(100.dp)
        )
    }
}


@Composable
fun tarjetasolicitud(
    titulo: String,
    descripcion: String,
    accion: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                accion()
            },

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primary.copy(
                        alpha = 0.10f
                    )
            )
    ) {

        Column(
            modifier =
                Modifier.padding(18.dp)
        ) {

            Text(
                text = titulo,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color =
                    MaterialTheme.colorScheme.onBackground
            )


            Spacer(
                modifier = Modifier.height(5.dp)
            )


            Text(
                text = descripcion,
                fontSize = 14.sp,
                color =
                    MaterialTheme.colorScheme.onBackground
            )
        }
    }
}


@Composable
fun formulariosolicitud(
    tipoSolicitud: String,
    fecha: String,
    cambiarFecha: (String) -> Unit,
    fechaFin: String,
    cambiarFechaFin: (String) -> Unit,
    horaSalida: String,
    cambiarHoraSalida: (String) -> Unit,
    motivo: String,
    cambiarMotivo: (String) -> Unit,
    finTurno: String,
    enviar: () -> Unit
) {

    val context =
        LocalContext.current


    val calendario =
        Calendar.getInstance()


    val selectorFecha =
        DatePickerDialog(
            context,

            { _, year, month, day ->

                val dia =
                    day
                        .toString()
                        .padStart(
                            2,
                            '0'
                        )

                val mes =
                    (month + 1)
                        .toString()
                        .padStart(
                            2,
                            '0'
                        )

                cambiarFecha(
                    "$dia/$mes/$year"
                )
            },

            calendario.get(
                Calendar.YEAR
            ),

            calendario.get(
                Calendar.MONTH
            ),

            calendario.get(
                Calendar.DAY_OF_MONTH
            )
        )


    val selectorFechaFin =
        DatePickerDialog(
            context,

            { _, year, month, day ->

                val dia =
                    day
                        .toString()
                        .padStart(
                            2,
                            '0'
                        )

                val mes =
                    (month + 1)
                        .toString()
                        .padStart(
                            2,
                            '0'
                        )

                cambiarFechaFin(
                    "$dia/$mes/$year"
                )
            },

            calendario.get(
                Calendar.YEAR
            ),

            calendario.get(
                Calendar.MONTH
            ),

            calendario.get(
                Calendar.DAY_OF_MONTH
            )
        )


    val selectorHora =
        TimePickerDialog(
            context,

            { _, hour, minute ->

                val hora =
                    hour
                        .toString()
                        .padStart(
                            2,
                            '0'
                        )

                val minuto =
                    minute
                        .toString()
                        .padStart(
                            2,
                            '0'
                        )

                cambiarHoraSalida(
                    "$hora:$minuto"
                )
            },

            14,

            0,

            true
        )


    Card(
        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primary.copy(
                        alpha = 0.08f
                    )
            )
    ) {

        Column(
            modifier =
                Modifier.padding(18.dp)
        ) {

            Text(
                text =
                    when (
                        tipoSolicitud
                    ) {

                        "salida_anticipada" ->
                            "Solicitud de salida anticipada"

                        "aclaracion_retraso" ->
                            "Aclaración de retraso"

                        "vacaciones" ->
                            "Solicitud de vacaciones"

                        "permiso" ->
                            "Solicitud de permiso"

                        "cambio_turno" ->
                            "Solicitud de cambio de turno"

                        else ->
                            "Solicitud"
                    },

                fontSize = 20.sp,

                fontWeight =
                    FontWeight.Bold,

                color =
                    MaterialTheme.colorScheme.onBackground
            )


            Spacer(
                modifier =
                    Modifier.height(15.dp)
            )


            Button(
                onClick = {

                    selectorFecha.show()
                },

                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(
                    text =
                        if (
                            fecha == ""
                        ) {

                            if (
                                tipoSolicitud ==
                                "vacaciones"
                            ) {

                                "Seleccionar fecha de inicio"

                            } else {

                                "Seleccionar fecha"
                            }

                        } else {

                            fecha
                        }
                )
            }


            if (
                tipoSolicitud ==
                "vacaciones"
            ) {

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )


                Button(
                    onClick = {

                        selectorFechaFin.show()
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        text =
                            if (
                                fechaFin == ""
                            ) {

                                "Seleccionar fecha final"

                            } else {

                                fechaFin
                            }
                    )
                }
            }


            if (
                tipoSolicitud ==
                "salida_anticipada"
            ) {

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )


                Button(
                    onClick = {

                        selectorHora.show()
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        text =
                            if (
                                horaSalida == ""
                            ) {

                                "Seleccionar hora de salida"

                            } else {

                                horaSalida
                            }
                    )
                }


                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )


                Text(
                    text =
                        "Tu salida programada es a las $finTurno",

                    fontSize = 12.sp,

                    color =
                        MaterialTheme.colorScheme.onBackground
                )
            }


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            OutlinedTextField(
                value = motivo,

                onValueChange = {

                    cambiarMotivo(it)
                },

                modifier =
                    Modifier.fillMaxWidth(),

                label = {

                    Text(
                        "Motivo"
                    )
                },

                minLines = 3,

                maxLines = 5
            )


            Spacer(
                modifier =
                    Modifier.height(15.dp)
            )


            Text(
                text =
                    "La solicitud será enviada a Presidencia para su revisión.",

                fontSize = 13.sp,

                color =
                    MaterialTheme.colorScheme.onBackground
            )


            Spacer(
                modifier =
                    Modifier.height(15.dp)
            )


            Button(
                onClick = {

                    enviar()
                },

                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(
                    text =
                        "Enviar solicitud"
                )
            }
        }
    }
}


@Composable
fun solicitudguardada(
    tipo: String,
    fecha: String,
    estado: String,
    motivo: String,
    comentario: String
) {

    var mostrarDetalle by remember {
        mutableStateOf(false)
    }


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {

                mostrarDetalle =
                    !mostrarDetalle
            },

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primary.copy(
                        alpha = 0.10f
                    )
            )
    ) {

        Column(
            modifier =
                Modifier.padding(18.dp)
        ) {

            Row(
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(
                    text = tipo,

                    fontSize = 17.sp,

                    fontWeight =
                        FontWeight.Bold,

                    modifier =
                        Modifier.weight(1f),

                    color =
                        MaterialTheme.colorScheme.onBackground
                )


                Text(
                    text = estado,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        MaterialTheme.colorScheme.primary
                )
            }


            Spacer(
                modifier =
                    Modifier.height(5.dp)
            )


            Text(
                text = fecha,

                fontSize = 14.sp,

                color =
                    MaterialTheme.colorScheme.onBackground
            )


            if (
                mostrarDetalle
            ) {

                Spacer(
                    modifier =
                        Modifier.height(15.dp)
                )


                Text(
                    text = "Motivo",

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        MaterialTheme.colorScheme.onBackground
                )


                Text(
                    text = motivo,

                    color =
                        MaterialTheme.colorScheme.onBackground
                )


                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )


                Text(
                    text =
                        "Estado: $estado",

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        MaterialTheme.colorScheme.onBackground
                )


                if (
                    comentario != ""
                ) {

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )


                    Text(
                        text =
                            "Comentario de Presidencia",

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            MaterialTheme.colorScheme.onBackground
                    )


                    Spacer(
                        modifier =
                            Modifier.height(3.dp)
                    )


                    Text(
                        text =
                            comentario,

                        color =
                            MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}


fun fechavalida(
    fechaInicio: String,
    fechaFin: String
): Boolean {

    return try {

        val formato =
            SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.getDefault()
            )

        formato.isLenient =
            false


        val inicio =
            formato.parse(
                fechaInicio
            )

        val fin =
            formato.parse(
                fechaFin
            )


        if (
            inicio == null
            || fin == null
        ) {

            false

        } else {

            !fin.before(
                inicio
            )
        }

    } catch (
        e: Exception
    ) {

        false
    }
}


fun horavalida(
    horaSalida: String,
    finTurno: String
): Boolean {

    return try {

        val salidaPartes =
            horaSalida.split(":")

        val finPartes =
            finTurno.split(":")


        val salidaMinutos =
            salidaPartes[0].toInt() * 60 +
                    salidaPartes[1].toInt()


        val finMinutos =
            finPartes[0].toInt() * 60 +
                    finPartes[1].toInt()


        salidaMinutos <
                finMinutos

    } catch (
        e: Exception
    ) {

        false
    }
}*/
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.OpcionCatalogo
import com.example.staffnest.model.SolicitudAlta
import com.example.staffnest.model.SolicitudApi
import com.example.staffnest.network.DatosConsulta
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.consultarPaginas
import com.example.staffnest.network.fechaActual
import com.example.staffnest.network.formatearFechaHora
import com.example.staffnest.network.nombreCatalogo
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberConsulta
import com.example.staffnest.network.rememberDatosAsistencias
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

@Composable
fun SolicitudesEmpleado() {
    val solicitudes = rememberConsulta {
        consultarPaginas(RetrofitClient.api::obtenerSolicitudes)
    }

    val tipos = rememberConsulta {
        peticion { token ->
            RetrofitClient.api.obtenerTiposSolicitud(token)
        }
    }

    var mostrarFormulario by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text(
            "Solicitudes",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        ContenidoConsulta(tipos) { catalogo ->
            if (mostrarFormulario) {
                FormularioSolicitud(
                    tipos = catalogo.filter {
                        it.nombre in listOf(
                            "permiso",
                            "vacaciones",
                            "salida_anticipada",
                            "aclaracion_retraso"
                        )
                    },
                    cancelar = { mostrarFormulario = false },
                    completar = {
                        mostrarFormulario = false
                        solicitudes.reintentar()
                    }
                )
            } else {
                Button(
                    onClick = { mostrarFormulario = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Nueva solicitud")
                }
            }
        }

        Text(
            "Mis solicitudes",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        ContenidoConsulta(solicitudes) { lista ->
            if (lista.isEmpty()) {
                Text("No hay solicitudes registradas.")
            }

            lista.forEach { solicitud ->
                TarjetaSolicitud(
                    solicitud,
                    tipos.datos.orEmpty()
                )
            }
        }
    }
}

@Composable
fun FormularioSolicitud(
    tipos: List<OpcionCatalogo>,
    cancelar: () -> Unit,
    completar: () -> Unit
) {
    val usuario = SesionActual.usuario ?: return
    val asistencias = rememberDatosAsistencias(usuario.id)
    val scope = rememberCoroutineScope()

    var tipoId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }
    var asistenciaId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }
    var motivo by rememberSaveable { mutableStateOf("") }
    var inicio by rememberSaveable {
        mutableStateOf(fechaActual().toString())
    }
    var fin by rememberSaveable {
        mutableStateOf(fechaActual().toString())
    }
    var salida by rememberSaveable { mutableStateOf("") }

    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    val tipo = tipos.find { it.id == tipoId }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SelectorPersonal(
                titulo = tipo?.let {
                    nombreCatalogo(it.nombre)
                } ?: "Tipo de solicitud",
                opciones = tipos.map {
                    nombreCatalogo(it.nombre)
                },
                habilitado = !guardando,
                seleccionar = { opcion ->
                    tipoId = tipos.find {
                        nombreCatalogo(it.nombre) == opcion
                    }?.id

                    asistenciaId = null
                    mensaje = ""
                }
            )

            if (tipo?.nombre in listOf("permiso", "vacaciones")) {
                OutlinedTextField(
                    value = inicio,
                    onValueChange = { inicio = it },
                    label = { Text("Inicio (AAAA-MM-DD)") },
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = fin,
                    onValueChange = { fin = it },
                    label = { Text("Fin (AAAA-MM-DD)") },
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (tipo?.nombre in listOf(
                    "salida_anticipada",
                    "aclaracion_retraso"
                )
            ) {
                val opciones = asistencias.asistencias.orEmpty()
                    .filter {
                        if (tipo?.nombre == "aclaracion_retraso") {
                            it.estatusEntrada == "entrada_tardia"
                        } else {
                            it.salida == null &&
                                    Instant.parse(it.finProgramado)
                                        .isAfter(Instant.now())
                        }
                    }

                val etiquetas = opciones.map {
                    "${it.id} - ${it.nombreTurno} - " +
                            formatearFechaHora(it.inicioProgramado)
                }

                SelectorPersonal(
                    titulo = "Asistencia: ${asistenciaId ?: "Seleccionar"}",
                    opciones = etiquetas,
                    habilitado = !guardando,
                    seleccionar = {
                        asistenciaId = it.substringBefore(" - ").toIntOrNull()
                    }
                )

                if (opciones.isEmpty()) {
                    Text("No hay asistencias disponibles para esta solicitud.")
                }

                if (tipo?.nombre == "salida_anticipada") {
                    OutlinedTextField(
                        value = salida,
                        onValueChange = { salida = it },
                        label = { Text("Salida (AAAA-MM-DD HH:mm)") },
                        enabled = !guardando,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            OutlinedTextField(
                value = motivo,
                onValueChange = { motivo = it },
                label = { Text("Motivo") },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                enabled = !guardando &&
                        tipo != null && motivo.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val detalles = mutableMapOf<String, Any>(
                        "version" to 1
                    )

                    when (tipo?.nombre) {
                        "permiso", "vacaciones" -> {
                            val fechaInicio = runCatching {
                                LocalDate.parse(inicio)
                            }.getOrNull()

                            val fechaFin = runCatching {
                                LocalDate.parse(fin)
                            }.getOrNull()

                            if (fechaInicio == null ||
                                fechaFin == null ||
                                fechaInicio < fechaActual() ||
                                fechaFin < fechaInicio
                            ) {
                                mensaje = "Periodo inválido"
                                return@Button
                            }

                            detalles["fecha_inicio"] = inicio
                            detalles["fecha_fin"] = fin
                        }

                        "aclaracion_retraso" -> {
                            val id = asistenciaId

                            if (id == null) {
                                mensaje = "Selecciona una asistencia."
                                return@Button
                            }

                            detalles["asistencia_id"] = id
                            detalles["modalidad"] = "justificacion."
                        }

                        "salida_anticipada" -> {
                            val id = asistenciaId

                            val fechaSalida = runCatching {
                                LocalDateTime.parse(
                                    salida.replace(" ", "T")
                                ).atZone(
                                    ZoneId.of("America/Monterrey")
                                ).toInstant()
                            }.getOrNull()

                            if (id == null || fechaSalida == null) {
                                mensaje = "Asistencia u hora inválida."
                                return@Button
                            }

                            detalles["asistencia_id"] = id
                            detalles["salida_solicitada"] =
                                fechaSalida.toString()
                        }

                        else -> return@Button
                    }

                    val id = tipoId ?: return@Button

                    guardando = true
                    mensaje = ""

                    scope.launch {
                        try {
                            val resultado = peticion { token ->
                                RetrofitClient.api.crearSolicitud(
                                    token,
                                    SolicitudAlta(
                                        id, motivo.trim(), detalles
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
                    if (guardando) "Enviando..."
                    else "Enviar solicitud"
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
fun TarjetaSolicitud(
    solicitud: SolicitudApi,
    tipos: List<OpcionCatalogo>,
    empleado: String? = null
) {
    val tipo = tipos.find {
        it.id == solicitud.tipoSolicitudId
    }?.nombre

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                nombreCatalogo(tipo ?: "Solicitud"),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            if (empleado != null) {
                Text("Empleado: $empleado")
            }

            Text("Estado: ${nombreCatalogo(solicitud.estatus)}")
            Text(formatearFechaHora(solicitud.creadaEn))
            Text(solicitud.motivo)

            solicitud.detalles["fecha_inicio"]?.let {
                Text("Inicio: $it")
            }

            solicitud.detalles["fecha_fin"]?.let {
                Text("Fin: $it")
            }

            solicitud.detalles["salida_solicitada"]?.let {
                Text("Salida solicitada: ${formatearFechaHora(it.toString())}")
            }

            solicitud.comentarioResolucion?.let {
                Text("Resolución: $it")
            }
        }
    }
}

@Composable
fun <T> ContenidoConsulta(
    consulta: DatosConsulta<T>,
    contenido: @Composable (T) -> Unit
) {
    val datos = consulta.datos

    when {
        consulta.cargando -> CircularProgressIndicator()

        datos == null -> {
            Text(consulta.mensaje)

            Button(onClick = consulta.reintentar) {
                Text("Reintentar")
            }
        }

        else -> {
            contenido(datos)

            TextButton(onClick = consulta.reintentar) {
                Text("Actualizar")
            }
        }
    }
}