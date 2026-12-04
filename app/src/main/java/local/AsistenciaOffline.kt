package com.example.staffnest.local

import android.content.Context
import android.location.Location
import android.util.Log
import androidx.room.withTransaction
import com.example.staffnest.network.ResultadoPeticion
import com.example.staffnest.network.SesionActual
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.format.DateTimeFormatterBuilder

data class AsistenciaProvisional(
    val asistencia: AsistenciaLocal,
    val entradaPendiente: String?,
    val salidaPendiente: String?
) {
    val entrada: String? get() = asistencia.entrada ?: entradaPendiente

    val salida: String? get() = asistencia.salida ?: salidaPendiente
}


suspend fun consultarAsistenciaOffline(
    contexto: Context
): List<AsistenciaProvisional> = withContext(Dispatchers.IO) {

    val usuario = SesionActual.usuario ?: error("No hay una sesión activa.")

    check(usuario.rol == "empleado")
    check(SesionActual.obtenerToken() != null)

    val base = BaseDatosOffline.obtener(contexto, usuario.id)

    val dao = base.datosDao()

    base.withTransaction {
        val sesion = dao.consultarContexto() ?: error("No hay datos offline disponibles.")

        check(sesion.usuarioId == usuario.id)
        check(Instant.parse(sesion.sesionExpiraEn).isAfter(Instant.now()))

        dao.consultarAsistenciasUsuario(usuario.id)
            .map { asistencia ->
                val marcas = dao.consultarMarcasAsistencia(
                    asistencia.id
                ).filter {
                    it.registradoPorId == usuario.id && it.estadoSync == "pendiente"
                }

                AsistenciaProvisional(
                    asistencia = asistencia,
                    entradaPendiente = marcas.firstOrNull {
                        it.tipo == "entrada"
                    }?.ocurridoEn,
                    salidaPendiente = marcas.firstOrNull {
                        it.tipo == "salida"
                    }?.ocurridoEn
                )
            }
    }
}


fun tipoMarcaDisponible(
    datos: AsistenciaProvisional,
    ahora: Instant = Instant.now()
): String? {
    val inicio = Instant.parse(
        datos.asistencia.inicioProgramado
    )
    val fin = Instant.parse(
        datos.asistencia.finProgramado
    )

    return when {
        datos.entrada == null &&
                datos.salida == null &&
                !ahora.isBefore(inicio.minusSeconds(1800)) &&
                !ahora.isAfter(fin) -> "entrada"

        datos.entrada != null &&
                datos.salida == null &&
                !ahora.isBefore(Instant.parse(datos.entrada)) &&
                !ahora.isAfter(fin.plusSeconds(7200)) -> "salida"

        else -> null
    }
}


suspend fun registrarMarcaOffline(
    contexto: Context,
    asistenciaId: Int,
    tipo: String,
    ubicacion: Location
): ResultadoPeticion<Unit> = withContext(Dispatchers.IO) {

    try {
        val usuario = SesionActual.usuario
            ?: error("No hay una sesión activa.")

        val token = SesionActual.obtenerToken()
            ?: error("La sesión ha expirado.")

        require(usuario.rol == "empleado")
        require(tipo in setOf("entrada", "salida"))

        val base = BaseDatosOffline.obtener(
            contexto, usuario.id
        )

        val dao = base.datosDao()

        base.withTransaction {
            val sesion = dao.consultarContexto() ?: error("No hay datos offline disponibles.")

            val ahora = Instant.now()

            check(sesion.usuarioId == usuario.id)
            check(
                Instant.parse(sesion.sesionExpiraEn)
                    .isAfter(ahora)
            ) {
                "La sesión ha expirado."
            }

            val asistencia = dao.consultarAsistencia(
                asistenciaId
            ) ?: error("Asistencia no encontrada.")

            check(asistencia.usuarioId == usuario.id)
            check(asistencia.estanciaId == usuario.estancia_id)

            val estancia = dao.consultarEstancia(
                asistencia.estanciaId
            ) ?: error("No hay información de la estancia.")

            check(estancia.activo) {
                "La estancia no está activa."
            }

            val distancia = FloatArray(1)

            Location.distanceBetween(
                ubicacion.latitude,
                ubicacion.longitude,
                estancia.latitud,
                estancia.longitud,
                distancia
            )

            check(distancia[0] <= 200f) {
                "Debes estar cerca de tu estancia para registrarte."
            }

            val marcas = dao.consultarMarcasAsistencia(
                asistenciaId
            ).filter {
                it.registradoPorId == usuario.id &&
                        it.estadoSync == "pendiente"
            }

            val datos = AsistenciaProvisional(
                asistencia = asistencia,
                entradaPendiente = marcas.firstOrNull {
                    it.tipo == "entrada"
                }?.ocurridoEn,
                salidaPendiente = marcas.firstOrNull {
                    it.tipo == "salida"
                }?.ocurridoEn
            )

            check(tipoMarcaDisponible(datos, ahora) == tipo) {
                "No es posible registrar esta asistencia."
            }

            val fecha = DateTimeFormatterBuilder()
                .appendInstant(3)
                .toFormatter()
                .format(ahora)

            check(SesionActual.obtenerToken() == token)

            dao.guardarMarca(
                MarcaProvisional(
                    asistenciaId = asistenciaId,
                    registradoPorId = usuario.id,
                    tipo = tipo,
                    ocurridoEn = fecha,
                    latitud = ubicacion.latitude,
                    longitud = ubicacion.longitude
                )
            )
        }

        ResultadoPeticion(
            datos = Unit,
            exito = true,
            mensaje = "Asistencia guardada. Pendiente de sincronización."
        )

    } catch (e: CancellationException) {
        throw e
    } catch (e: IllegalStateException) {
        ResultadoPeticion(
            mensaje = e.message ?: "No fue posible registrar la asistencia."
        )
    } catch (e: Exception) {
        Log.e("StaffNestOffline", "Error al guardar marca", e)

        ResultadoPeticion(
            mensaje = "No fue posible guardar la asistencia offline."
        )
    }
}