package com.example.staffnest.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.Permiso
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.peticion
import kotlinx.coroutines.launch

@Composable
fun GestionPermisos(usuarioId: Int) {
    if (SesionActual.usuario?.rol != "responsable") return

    val scope = rememberCoroutineScope()
    var catalogo by remember(usuarioId) {
        mutableStateOf<List<Permiso>?>(null)
    }
    var concedidos by remember(usuarioId) {
        mutableStateOf(setOf<String>())
    }
    var cargando by remember { mutableStateOf(true) }
    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(0) }

    LaunchedEffect(usuarioId, intento) {
        cargando = true
        catalogo = null
        concedidos = emptySet()
        mensaje = ""

        val resultadoCatalogo = peticion { token ->
            RetrofitClient.api.obtenerCatalogoPermisos(token)
        }

        val resultadoPermisos = peticion { token ->
            RetrofitClient.api.obtenerPermisos(token, usuarioId)
        }

        if (resultadoCatalogo.exito && resultadoCatalogo.datos != null &&
            resultadoPermisos.exito && resultadoPermisos.datos != null
        ) {
            catalogo = resultadoCatalogo.datos
            concedidos = resultadoPermisos.datos.map { it.clave }.toSet()
        } else {
            mensaje = resultadoCatalogo.mensaje.ifBlank {
                resultadoPermisos.mensaje.ifBlank {
                    "No fue posible consultar los permisos."
                }
            }
        }

        cargando = false
    }

    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
        Text(
            text = "Permisos del asistente.",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (cargando) {
            CircularProgressIndicator()
        } else if (catalogo == null) {
            Text(mensaje)
            Button(onClick = { intento++ }) {
                Text("Reintentar")
            }
        } else {
            catalogo?.forEach { permiso ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = permiso.clave in concedidos,
                        enabled = !guardando,
                        onCheckedChange = { autorizado ->
                            if (!guardando) {
                                guardando = true
                                mensaje = ""

                                scope.launch {
                                    try {
                                        val resultado = peticion { token ->
                                            if (autorizado) {
                                                RetrofitClient.api.concederPermiso(
                                                    token, usuarioId, permiso.clave
                                                )
                                            } else {
                                                RetrofitClient.api.retirarPermiso(
                                                    token, usuarioId, permiso.clave
                                                )
                                            }
                                        }

                                        if (resultado.exito) {
                                            concedidos = if (autorizado) {
                                                concedidos + permiso.clave
                                            } else {
                                                concedidos - permiso.clave
                                            }
                                        } else {
                                            mensaje = resultado.mensaje
                                        }
                                    } finally {
                                        guardando = false
                                    }
                                }
                            }
                        }
                    )

                    Text(
                        text = permiso.descripcion,
                        fontSize = 14.sp
                    )
                }
            }

            if (guardando) Text("Actualizando permisos...")

            if (mensaje.isNotBlank()) {
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}