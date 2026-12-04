package com.example.staffnest.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.staffnest.local.ContextoOffline
import com.example.staffnest.local.SincronizacionOffline
import com.example.staffnest.model.Perfil
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.cerrarSesionActual
import com.example.staffnest.network.tieneConexion
import com.example.staffnest.screens.Asistente
import com.example.staffnest.screens.Empleado
import com.example.staffnest.screens.Presidencia
import com.example.staffnest.screens.Responsable
import com.example.staffnest.screens.login
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import kotlin.time.Duration.Companion.seconds

@Composable
fun Navegacion() {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    val contexto = LocalContext.current
    val usuario = SesionActual.usuario

    LaunchedEffect(usuario) {
        if (usuario != null) {
            while (SesionActual.obtenerToken() != null) {
                delay(1.seconds)
            }
        }
    }

    LaunchedEffect(usuario?.id) {
        if (usuario != null) {
            var actualizar = true
            var ultimoIntento: Instant? = null

            while (SesionActual.usuario?.id == usuario.id &&
                SesionActual.obtenerToken() != null
            ) {
                if (tieneConexion(contexto)) {
                    val ahora = Instant.now()

                    val correspondeActualizar =
                        ultimoIntento?.let {
                            !ahora.isBefore(it.plusSeconds(600))
                        } ?: true

                    if (actualizar || correspondeActualizar) {
                        val resultado = SincronizacionOffline.ejecutar(contexto)

                        ultimoIntento = Instant.now()
                        actualizar = !resultado.exito

                        if (SesionActual.usuario?.id == usuario.id &&
                            resultado.mensaje.isNotBlank() &&
                            !resultado.sinConexion
                        ) {
                            Toast.makeText(
                                contexto,
                                resultado.mensaje,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } else {
                    actualizar = true
                }

                delay(15.seconds)
            }
        }
    }

    val cerrar: () -> Unit = {
        scope.launch {
            val revocada = cerrarSesionActual()

            if (!revocada) {
                Toast.makeText(
                    contexto,
                    "Sesión local cerrada. No se pudo confirmar el cierre en el servidor.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    NavHost(
        navController = nav,
        startDestination = Ruta.Login.ruta
    ) {
        composable(Ruta.Login.ruta) {
            login(
                entrar = { perfil ->
                    val destino = when (perfil) {
                        Perfil.PRESIDENCIA -> Ruta.Presidencia.ruta
                        Perfil.RESPONSABLE -> Ruta.Responsable.ruta
                        Perfil.ASISTENTE -> Ruta.Asistente.ruta
                        Perfil.EMPLEADO -> Ruta.Empleado.ruta
                    }

                    nav.navigate(destino) {
                        popUpTo(Ruta.Login.ruta) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Ruta.Presidencia.ruta) {
            ValidarSesion(nav, "presidente") {
                Presidencia(cerrarsesion = cerrar)
            }
        }

        composable(Ruta.Responsable.ruta) {
            ValidarSesion(nav, "responsable") {
                Responsable(cerrarsesion = cerrar)
            }
        }

        composable(Ruta.Asistente.ruta) {
            ValidarSesion(nav, "asistente") {
                Asistente(cerrarsesion = cerrar)
            }
        }

        composable(Ruta.Empleado.ruta) {
            ValidarSesion(nav, "empleado") {
                Empleado(cerrarsesion = cerrar)
            }
        }
    }
}

@Composable
fun ValidarSesion(
    nav: NavHostController,
    rol: String,
    contenido: @Composable () -> Unit
) {
    val usuario = SesionActual.usuario

    if (usuario != null && usuario.rol == rol) {
        contenido()
    } else {
        LaunchedEffect(Unit) {
            cerrarsesion(nav)
        }
    }
}

fun cerrarsesion(nav: NavHostController) {
    SesionActual.limpiar()

    if (nav.currentDestination?.route != Ruta.Login.ruta) {
        nav.navigate(Ruta.Login.ruta) {
            popUpTo(nav.graph.id) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }
}