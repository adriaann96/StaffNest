package com.example.staffnest.local

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import com.example.staffnest.model.DatosMarcaOffline
import com.example.staffnest.network.ResultadoPeticion
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.peticion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException

object SincronizacionOffline {

    private val mutex = Mutex()

    suspend fun ejecutar(
        contexto: Context
    ): ResultadoPeticion<Int> = mutex.withLock {
        val usuario = SesionActual.usuario
            ?: return@withLock ResultadoPeticion(mensaje = "No hay una sesión activa.")

        val token = SesionActual.obtenerToken()
            ?: return@withLock ResultadoPeticion(mensaje = "La sesión ha expirado.")

        var sincronizadas = 0
        var rechazadas = 0

        try {
            val validacion = peticion { RetrofitClient.api.obtenerSesion(it) }

            if (!validacion.exito ||
                validacion.datos?.id != usuario.id
            ) {
                return@withLock ResultadoPeticion(
                    mensaje = validacion.mensaje.ifBlank {
                        "No fue posible validar la sesión."
                    },
                    sinConexion = validacion.sinConexion
                )
            }

            val base = withContext(Dispatchers.IO) {
                BaseDatosOffline.obtener(contexto, usuario.id)
            }

            val dao = base.datosDao()

            val pendientes = dao.consultarMarcasPendientes()
                .filter {
                    it.registradoPorId == usuario.id
                }
                .sortedWith(
                    compareBy<MarcaProvisional> {
                        it.asistenciaId
                    }.thenBy {
                        if (it.tipo == "entrada") 0 else 1
                    }.thenBy {
                        it.ocurridoEn
                    }.thenBy {
                        it.id
                    }
                )

            for (marca in pendientes) {

                check(SesionActual.obtenerToken() == token)

                if (usuario.rol != "empleado") {
                    continue
                }

                val latitud = marca.latitud
                val longitud = marca.longitud

                if (latitud == null || longitud == null ||
                    marca.tipo !in setOf("entrada", "salida")
                ) {
                    dao.rechazarMarca(marca.id)
                    rechazadas++
                    continue
                }

                val datos = DatosMarcaOffline(
                    ocurridoEn = marca.ocurridoEn,
                    latitud = latitud,
                    longitud = longitud
                )

                val respuesta = if (marca.tipo == "entrada") {
                    RetrofitClient.api.sincronizarEntrada(token, marca.asistenciaId, datos)
                } else {
                    RetrofitClient.api.sincronizarSalida(token, marca.asistenciaId, datos)
                }

                respuesta.errorBody()?.close()

                check(SesionActual.obtenerToken() == token)

                when {
                    respuesta.isSuccessful -> {
                        val asistencia = respuesta.body()
                            ?: error("Respuesta inválida del servidor.")

                        check(asistencia.id == marca.asistenciaId)
                        check(asistencia.usuarioId == usuario.id)

                        base.withTransaction {
                            check(
                                dao.actualizarMarcasConfirmadas(
                                    asistencia.id,
                                    asistencia.entrada,
                                    asistencia.salida,
                                    asistencia.estatusEntrada
                                ) == 1
                            )

                            check(dao.confirmarMarca(marca.id) == 1)
                        }

                        sincronizadas++
                    }

                    respuesta.code() == 401 -> {
                        SesionActual.limpiar()

                        return@withLock ResultadoPeticion(
                            mensaje = "La sesión perdió su validez."
                        )
                    }

                    respuesta.code() in setOf(400, 403, 404, 409, 422) -> {
                        dao.rechazarMarca(marca.id)
                        rechazadas++
                    }

                    else -> {
                        return@withLock ResultadoPeticion(
                            datos = sincronizadas,
                            mensaje = "La sincronización se reintentará."
                        )
                    }
                }
            }

            val actualizacion = ContextoOffline.descargar(contexto)

            ResultadoPeticion(
                datos = sincronizadas,
                exito = actualizacion.exito,
                sinConexion = actualizacion.sinConexion,
                mensaje = when {
                    rechazadas > 0 ->
                        "Sincronizadas: $sincronizadas. Rechazadas: $rechazadas."

                    sincronizadas > 0 ->
                        "Marcas sincronizadas: $sincronizadas."

                    else -> actualizacion.mensaje
                }
            )

        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            ResultadoPeticion(
                datos = sincronizadas,
                mensaje = "Sin conexión. Se conservaron los pendientes.",
                sinConexion = true
            )
        } catch (e: Exception) {
            Log.e(
                "StaffNestOffline",
                "Error durante la sincronización",
                e
            )

            ResultadoPeticion(
                datos = sincronizadas,
                mensaje = "No fue posible completar la sincronización."
            )
        }
    }
}