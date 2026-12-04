package com.example.staffnest.local

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import com.example.staffnest.network.ResultadoPeticion
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.peticion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

object ContextoOffline {

    private val mutex = Mutex()

    suspend fun descargar(
        contexto: Context
    ): ResultadoPeticion<Unit> = mutex.withLock {

        val usuario = SesionActual.usuario
            ?: return@withLock ResultadoPeticion(
                mensaje = "No hay una sesión activa."
            )

        val token = SesionActual.obtenerToken()
            ?: return@withLock ResultadoPeticion(
                mensaje = "Sesión expirada."
            )

        val resultado = peticion {
            RetrofitClient.api.obtenerSnapshot(it)
        }

        val snapshot = resultado.datos

        if (!resultado.exito || snapshot == null) {
            return@withLock ResultadoPeticion(
                mensaje = resultado.mensaje.ifBlank {
                    "No fue posible descargar los datos."
                },
                sinConexion = resultado.sinConexion
            )
        }

        try {
            require(snapshot.contextoLocal.id == 1)
            require(snapshot.contextoLocal.usuarioId == usuario.id)
            require(snapshot.usuario.any { it.id == usuario.id })

            withContext(Dispatchers.IO) {
                val base = BaseDatosOffline.obtener(contexto, usuario.id)

                val dao = base.datosDao()

                base.withTransaction {
                    check(SesionActual.obtenerToken() == token)

                    dao.ocultarEstancias()
                    dao.ocultarSalas()
                    dao.ocultarUsuarios()
                    dao.ocultarAsistencias()
                    dao.ocultarBitacoras()

                    dao.guardarEstancias(
                        snapshot.estancia.map {
                            it.copy(visible = true)
                        }
                    )

                    dao.guardarSalas(
                        snapshot.sala.map {
                            it.copy(visible = true)
                        }
                    )

                    dao.guardarUsuarios(
                        snapshot.usuario.map {
                            it.copy(visible = true)
                        }
                    )

                    dao.guardarAsistencias(
                        snapshot.asistencia.map {
                            it.copy(visible = true)
                        }
                    )

                    dao.limpiarPermisos()
                    dao.guardarPermisos(snapshot.permisoLocal)

                    for (bitacora in snapshot.bitacora) {
                        val anterior =
                            dao.consultarBitacoraGuardada(
                                bitacora.asistenciaId
                            )

                        if (anterior != null &&
                            anterior.estadoSync != "sincronizado"
                        ) {
                            continue
                        }

                        if (anterior != null &&
                            anterior.id != bitacora.id
                        ) {
                            dao.retirarBitacoraConfirmada(
                                anterior.asistenciaId
                            )
                        }

                        dao.actualizarBitacoras(
                            listOf(
                                bitacora.copy(
                                    visible = true,
                                    estadoSync = "sincronizado"
                                )
                            )
                        )
                    }

                    check(SesionActual.obtenerToken() == token)

                    dao.guardarContexto(snapshot.contextoLocal)
                }
            }

            ResultadoPeticion(
                datos = Unit,
                exito = true,
                mensaje = "Datos offline actualizados."
            )

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "StaffNestOffline",
                "Error al guardar el contexto offline",
                e
            )

            ResultadoPeticion(
                mensaje = "No fue posible guardar los datos offline."
            )
        }
    }
}