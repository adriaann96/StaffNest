package com.example.staffnest.network

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import retrofit2.Response

class DatosConsulta<T>(
    val datos: T?,
    val cargando: Boolean,
    val mensaje: String,
    val reintentar: () -> Unit
)

suspend fun <T> consultarPaginas(
    accion: suspend (String, Int, Int) -> Response<List<T>>
): ResultadoPeticion<List<T>> {
    val elementos = mutableListOf<T>()
    var offset = 0

    while (true) {
        val resultado = peticion { token ->
            accion(token, 100, offset)
        }

        val pagina = resultado.datos

        if (!resultado.exito || pagina == null) {
            return ResultadoPeticion(
                mensaje = resultado.mensaje.ifBlank {
                    "No fue posible consultar los datos."
                }
            )
        }

        elementos.addAll(pagina)

        if (pagina.size < 100) break

        offset += pagina.size
    }

    return ResultadoPeticion(datos = elementos, exito = true)
}

@Composable
fun <T> rememberConsulta(
    consultar: suspend () -> ResultadoPeticion<T>
): DatosConsulta<T> {
    val usuario = SesionActual.usuario

    var datos by remember(usuario) {
        mutableStateOf<T?>(null)
    }
    var cargando by remember { mutableStateOf(true) }
    var mensaje by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(0) }

    LaunchedEffect(usuario, intento) {
        cargando = true
        mensaje = ""
        datos = null

        val resultado = consultar()

        datos = resultado.datos
        mensaje = resultado.mensaje
        cargando = false
    }

    return DatosConsulta(
        datos, cargando, mensaje,
        reintentar = { intento++ }
    )
}

fun nombreCatalogo(nombre: String): String {
    return nombre.replace("_", " ")
        .replaceFirstChar { it.uppercase() }
}