package com.example.staffnest.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.staffnest.components.barrasuperior
import com.example.staffnest.components.botonmenu
import com.example.staffnest.model.DatosMarca
import com.example.staffnest.navigation.RutaEmpleado
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.formatearFechaHora
import com.example.staffnest.network.obtenerUbicacion
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberDatosAsistencias
import com.example.staffnest.network.tieneUbicacionPrecisa
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import kotlin.time.Duration.Companion.seconds

@Composable
fun Empleado(
    cerrarsesion: () -> Unit
) {

    val nav = rememberNavController()
    val entrada = nav.currentBackStackEntryAsState()
    val actual = entrada.value?.destination?.route

    Scaffold(

        topBar = {

            barrasuperior(
                cerrarsesion = cerrarsesion
            )
        },

        bottomBar = {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
            ) {

                botonmenu(
                    texto = "Registro",
                    activo = actual == RutaEmpleado.Registro.ruta,
                    modifier = Modifier.weight(1f)
                ) {

                    nav.navigate(
                        RutaEmpleado.Registro.ruta
                    )
                }

                botonmenu(
                    texto = "Mi horario",
                    activo = actual == RutaEmpleado.Horario.ruta,
                    modifier = Modifier.weight(1f)
                ) {

                    nav.navigate(
                        RutaEmpleado.Horario.ruta
                    )
                }

                botonmenu(
                    texto = "Estadísticas",
                    activo = actual == RutaEmpleado.Estadisticas.ruta,
                    modifier = Modifier.weight(1f)
                ) {

                    nav.navigate(
                        RutaEmpleado.Estadisticas.ruta
                    )
                }

                botonmenu(
                    texto = "Solicitudes",
                    activo = actual == RutaEmpleado.Solicitudes.ruta,
                    modifier = Modifier.weight(1f)
                ) {

                    nav.navigate(
                        RutaEmpleado.Solicitudes.ruta
                    )
                }
            }
        }

    ) { espacio ->

        NavHost(
            navController = nav,
            startDestination = RutaEmpleado.Registro.ruta,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(espacio)
        ) {

            composable(
                RutaEmpleado.Registro.ruta
            ) {
                RegistroEmpleado()
            }

            composable(
                RutaEmpleado.Horario.ruta
            ) {
                HorarioEmpleado()
            }

            composable(
                RutaEmpleado.Estadisticas.ruta
            ) {
                EstadisticasEmpleado(
                    verHistorial = {
                        nav.navigate(
                            RutaEmpleado.Historial.ruta
                        )
                    }
                )
            }
            composable(
                RutaEmpleado.Historial.ruta
            ) {
                HistorialAsistenciaEmpleado(
                    regresar = {
                        nav.popBackStack()
                    }
                )
            }

            composable(
                RutaEmpleado.Solicitudes.ruta
            ) {
                SolicitudesEmpleado()
            }
        }
    }
}


@Composable
fun RegistroEmpleado() {
    val usuario = SesionActual.usuario ?: return
    val datos = rememberDatosAsistencias(usuario.id)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var codigo by remember { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var mostrarCodigo by rememberSaveable { mutableStateOf(false) }
    var ahora by remember { mutableStateOf(Instant.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            ahora = Instant.now()
            delay(1.seconds)
        }
    }

    val solicitarUbicacion = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        mensaje = if (
            permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true
        ) {
            "Ubicación autorizada. Confirma nuevamente."
        } else {
            "Se requiere permiso de ubicación."
        }
    }

    val asistencias = datos.asistencias.orEmpty()

    val asistencia = asistencias.firstOrNull {
        val entrada = it.entrada
        val fin = Instant.parse(it.finProgramado)

        entrada != null && it.salida == null &&
                !ahora.isAfter(fin.plusSeconds(7200))
    } ?: asistencias.firstOrNull {
        val inicio = Instant.parse(it.inicioProgramado)
        val fin = Instant.parse(it.finProgramado)

        it.entrada == null &&
                !ahora.isBefore(inicio.minusSeconds(1800)) &&
                !ahora.isAfter(fin)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "Registro",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        when {
            datos.cargando -> CircularProgressIndicator()

            datos.sinConexion -> {
                RegistroOffline(
                    reintentar = datos.reintentar
                )
            }

            datos.mensaje.isNotBlank() -> {
                Text(datos.mensaje)
                Button(onClick = datos.reintentar) {
                    Text("Reintentar")
                }
            }

            asistencia == null -> {
                Text("No hay una asistencia disponible para registrar.")

                Button(onClick = datos.reintentar) {
                    Text("Actualizar")
                }
            }

            else -> {
                val registrarEntrada = asistencia.entrada == null

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            asistencia.nombreTurno,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Inicio: ${formatearFechaHora(asistencia.inicioProgramado)}"
                        )
                        Text(
                            "Fin: ${formatearFechaHora(asistencia.finProgramado)}"
                        )
                        Text(
                            "Entrada: ${formatearFechaHora(asistencia.entrada)}"
                        )
                        Text(
                            "Salida: ${formatearFechaHora(asistencia.salida)}"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (!mostrarCodigo) {
                    Button(
                        onClick = { mostrarCodigo = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (registrarEntrada) "Registrar entrada"
                            else "Registrar salida"
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = codigo,
                        onValueChange = {
                            if (it.length <= 5 &&
                                it.all { caracter -> caracter in '0'..'9' }
                            ) {
                                codigo = it
                            }
                        },
                        label = { Text("Código de asistencia") },
                        enabled = !guardando,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        enabled = !guardando && codigo.length == 5,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (!tieneUbicacionPrecisa(context)) {
                                solicitarUbicacion.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            } else {
                                guardando = true
                                mensaje = "Consultando ubicación..."

                                scope.launch {
                                    try {
                                        val ubicacion = obtenerUbicacion(context)

                                        if (ubicacion == null) {
                                            mensaje = "No fue posible obtener tu ubicación. Activa el GPS."
                                        } else {
                                            val marca = DatosMarca(
                                                codigo,
                                                ubicacion.latitude,
                                                ubicacion.longitude
                                            )

                                            val resultado = peticion { token ->
                                                if (registrarEntrada) {
                                                    RetrofitClient.api.registrarEntrada(
                                                        token, asistencia.id, marca
                                                    )
                                                } else {
                                                    RetrofitClient.api.registrarSalida(
                                                        token, asistencia.id, marca
                                                    )
                                                }
                                            }

                                            if (resultado.exito) {
                                                mensaje = if (registrarEntrada) {
                                                    "Entrada registrada correctamente."
                                                } else {
                                                    "Salida registrada correctamente."
                                                }

                                                codigo = ""
                                                mostrarCodigo = false
                                                datos.reintentar()
                                            } else {
                                                mensaje = resultado.mensaje
                                            }
                                        }
                                    } finally {
                                        guardando = false
                                    }
                                }
                            }
                        }
                    ) {
                        Text(
                            if (guardando) "Registrando..."
                            else "Confirmar código"
                        )
                    }

                    TextButton(
                        enabled = !guardando,
                        onClick = {
                            codigo = ""
                            mostrarCodigo = false
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            }
        }

        if (mensaje.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(mensaje)
        }
    }
}