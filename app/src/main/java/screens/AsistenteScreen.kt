package com.example.staffnest.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.staffnest.components.barrasuperior
import com.example.staffnest.components.botonmenu
import com.example.staffnest.model.listaEstanciasPresidencia
import com.example.staffnest.navigation.RutaAsistente
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import com.example.staffnest.model.Permiso
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.peticion

@Composable
fun Asistente(
    cerrarsesion: () -> Unit
) {
    val usuario = SesionActual.usuario ?: return

    var permisos by remember(usuario.id) {
        mutableStateOf<List<Permiso>?>(null)
    }
    var mensaje by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(0) }

    LaunchedEffect(usuario.id, intento) {
        permisos = null
        mensaje = ""

        val resultado = peticion { token ->
            RetrofitClient.api.obtenerPermisos(token, usuario.id)
        }

        if (resultado.exito && resultado.datos != null) {
            permisos = resultado.datos
        } else {
            mensaje = resultado.mensaje.ifBlank {
                "No fue posible consultar los permisos"
            }
        }
    }

    val permisosActuales = permisos

    if (permisosActuales == null) {
        Scaffold(
            topBar = {
                barrasuperior(cerrarsesion = cerrarsesion)
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (mensaje.isBlank()) {
                    CircularProgressIndicator()
                    Text("Consultando permisos...")
                } else {
                    Text(mensaje)
                    Button(onClick = { intento++ }) {
                        Text("Reintentar")
                    }
                }
            }
        }
        return
    }

    val nav = rememberNavController()

    val entrada by nav.currentBackStackEntryAsState()

    val actual = entrada?.destination?.route

    val claves = permisosActuales.map { it.clave }.toSet()

    val verSalas = "sala.ver" in claves
    val gestionarPersonal = "personal.ver" in claves
    val gestionarHorarios = "turno_template.ver" in claves
    val gestionarIncidencias = "incidente.ver" in claves
    val registrarAsistencia = "asistencia.ver" in claves &&
            "asistencia.registrar" in claves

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
                    .background(
                        MaterialTheme.colorScheme.primary
                    )
            ) {

                botonmenu(
                    texto = "Inicio",
                    activo = actual == RutaAsistente.Inicio.ruta,
                    modifier = Modifier.weight(1f)
                ) {
                    nav.navigate(
                        RutaAsistente.Inicio.ruta
                    )
                }

                if (gestionarPersonal) {
                    botonmenu(
                        texto = "Personal",
                        activo = actual == RutaAsistente.Personal.ruta,
                        modifier = Modifier.weight(1f)
                    ) {
                        nav.navigate(
                            RutaAsistente.Personal.ruta
                        )
                    }
                }

                if (gestionarHorarios) {
                    botonmenu(
                        texto = "Horarios",
                        activo = actual == RutaAsistente.Horarios.ruta,
                        modifier = Modifier.weight(1f)
                    ) {
                        nav.navigate(
                            RutaAsistente.Horarios.ruta
                        )
                    }
                }

                if (gestionarIncidencias) {
                    botonmenu(
                        texto = "Incidencias",
                        activo = actual == RutaAsistente.Incidencias.ruta,
                        modifier = Modifier.weight(1f)
                    ) {
                        nav.navigate(
                            RutaAsistente.Incidencias.ruta
                        )
                    }
                }
            }
        }

    ) { paddingValues ->

        NavHost(
            navController = nav,

            startDestination = RutaAsistente.Inicio.ruta,

            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            composable(
                RutaAsistente.Inicio.ruta
            ) {
                InicioAsistente(
                    permisos = permisosActuales,
                    verSalas = verSalas,
                    gestionarPersonal = gestionarPersonal,
                    gestionarHorarios = gestionarHorarios,
                    gestionarIncidencias = gestionarIncidencias,
                    puedeRegistrarAsistencia = registrarAsistencia,

                    registrarAsistencia = {
                        nav.navigate(
                            RutaAsistente.Asistencia.ruta
                        )
                    },

                    verSala = { salaId ->
                        nav.navigate(
                            "asistente_detalle_sala/$salaId"
                        )
                    }
                )
            }

            composable(
                RutaAsistente.Personal.ruta
            ) {
                if (gestionarPersonal) {
                    personalresponsable()
                } else {
                    pantallavacia("Acceso no autorizado")
                }
            }

            composable(
                RutaAsistente.Horarios.ruta
            ) {
                if (gestionarHorarios) {
                    horariosresponsable()
                } else {
                    pantallavacia("Acceso no autorizado")
                }
            }

            composable(
                RutaAsistente.Incidencias.ruta
            ) {
                if (gestionarIncidencias) {
                    incidenciasresponsable()
                } else {
                    pantallavacia("Acceso no autorizado")
                }
            }

            composable(
                RutaAsistente.Asistencia.ruta
            ) {
                if (registrarAsistencia) {
                    asistenciaresponsable(
                        regresar = {
                            nav.popBackStack()
                        }
                    )
                } else {
                    pantallavacia("Acceso no autorizado")
                }
            }

            composable(
                RutaAsistente.DetalleSala.ruta
            ) { backStackEntry ->

                if (verSalas) {

                    val salaId =
                        backStackEntry
                            .arguments
                            ?.getString("salaId")
                            ?.toIntOrNull()

                    val estancia =
                        listaEstanciasPresidencia.first {
                            it.id == 2
                        }

                    val sala =
                        estancia.salas.firstOrNull {
                            it.id == salaId
                        }

                    if (sala != null) {
                        detallesala(
                            sala = sala,
                            regresar = {
                                nav.popBackStack()
                            }
                        )
                    }

                } else {
                    pantallavacia("Acceso no autorizado")
                }
            }
        }
    }
}
