package com.example.staffnest.network

import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

class ResultadoPeticion<T>(
    val datos: T? = null,
    val mensaje: String = "",
    val exito: Boolean = false,
    val sinConexion: Boolean = false
)

suspend fun <T> peticion(
    accion: suspend (String) -> Response<T>
): ResultadoPeticion<T> {
    val token = SesionActual.obtenerToken() ?: return ResultadoPeticion(mensaje = "Sesión expirada")

    return try {
        val respuesta = accion(token)

        if (SesionActual.obtenerToken() != token) {
            respuesta.errorBody()?.close()
            return ResultadoPeticion(mensaje = "La sesión cambió")
        }

        if (respuesta.isSuccessful) {
            ResultadoPeticion(
                datos = respuesta.body(),
                exito = true
            )
        } else {
            val detalle = runCatching {
                respuesta.errorBody()?.use { cuerpo ->
                    JsonParser.parseString(cuerpo.string())
                        .asJsonObject
                        .get("detail")
                        .asString
                }
            }.getOrNull()

            val mensaje = when (respuesta.code()) {
                400 -> "Petición inválida"
                401 -> {
                    SesionActual.limpiar()
                    "Sesión inválida o expirada"
                }
                403 -> "No tienes autorización para realizar esta acción"
                404 -> "Contenido no encontrado"
                409 -> detalle ?: "Conflicto con datos existentes"
                422 -> "Datos ingresados inválidos"
                429 -> "Límite de peticiones alcanzado. Intente más tarde"
                else -> "Error del servidor"
            }

            ResultadoPeticion(mensaje = mensaje)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: IOException) {
        ResultadoPeticion(
            mensaje = "No hay conexión con el servidor",
            sinConexion = true
        )
    } catch (_: Exception) {
        ResultadoPeticion(mensaje = "No fue posible realizar la petición")
    }
}