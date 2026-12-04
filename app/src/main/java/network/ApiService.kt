package com.example.staffnest.network

import com.example.staffnest.model.AltaRespuesta
import com.example.staffnest.model.AsistenciaAlta
import com.example.staffnest.model.AsistenciaApi
import com.example.staffnest.model.AusenciaAlta
import com.example.staffnest.model.AusenciaApi
import com.example.staffnest.model.CodigoVigente
import com.example.staffnest.model.ConjuntoDiarioAlta
import com.example.staffnest.model.ConjuntoDiarioApi
import com.example.staffnest.model.DatosMarca
import com.example.staffnest.model.DatosMarcaOffline
import com.example.staffnest.model.EstadisticasAsistenciaApi
import com.example.staffnest.model.EstadisticasPersonalApi
import com.example.staffnest.model.EstanciaApi
import com.example.staffnest.model.IncidenteAlta
import com.example.staffnest.model.IncidenteApi
import com.example.staffnest.model.IncidenteEstado
import com.example.staffnest.model.InicioSesion
import com.example.staffnest.model.OpcionCatalogo
import com.example.staffnest.model.Permiso
import com.example.staffnest.model.PersonalApi
import com.example.staffnest.model.ReportePersonalApi
import com.example.staffnest.model.ResumenPresidenciaApi
import com.example.staffnest.model.SalaApi
import com.example.staffnest.model.SnapshotApi
import com.example.staffnest.model.SolicitudAlta
import com.example.staffnest.model.SolicitudApi
import com.example.staffnest.model.SolicitudResolucion
import com.example.staffnest.model.TareaAlta
import com.example.staffnest.model.TareaApi
import com.example.staffnest.model.TareaCompletado
import com.example.staffnest.model.TokenSesion
import com.example.staffnest.model.TurnoAlta
import com.example.staffnest.model.TurnoApi
import com.example.staffnest.model.UsuarioAlta
import com.example.staffnest.model.UsuarioApi
import com.example.staffnest.model.UsuarioBaja
import com.example.staffnest.model.UsuarioEdicion
import com.example.staffnest.model.UsuarioSesion
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("api/v1/ping")
    suspend fun ping(): Response<ResponseBody>

    @POST("api/v1/sesiones")
    suspend fun iniciarSesion(
        @Body datos: InicioSesion
    ): Response<TokenSesion>

    @GET("api/v1/sesiones/actual")
    suspend fun obtenerSesion(
        @Header("Authorization") token: String
    ): Response<UsuarioSesion>

    @GET("api/v1/movil/snapshot")
    suspend fun obtenerSnapshot(
        @Header("Authorization") token: String
    ): Response<SnapshotApi>

    @DELETE("api/v1/sesiones/actual")
    suspend fun cerrarSesion(
        @Header("Authorization") token: String
    ): Response<Unit>

    @GET("api/v1/usuarios/{usuario_id}/permisos")
    suspend fun obtenerPermisos(
        @Header("Authorization") token: String,
        @Path("usuario_id") usuarioId: Int
    ): Response<List<Permiso>>

    @GET("api/v1/estancias/{estancia_id}")
    suspend fun obtenerEstancia(
        @Header("Authorization") token: String,
        @Path("estancia_id") estanciaId: Int
    ): Response<EstanciaApi>

    @GET("api/v1/estancias/{estancia_id}/salas")
    suspend fun obtenerSalas(
        @Header("Authorization") token: String,
        @Path("estancia_id") estanciaId: Int
    ): Response<List<SalaApi>>

    @POST("api/v1/usuarios")
    suspend fun crearUsuario(
        @Header("Authorization") token: String,
        @Body datos: UsuarioAlta
    ): Response<AltaRespuesta>

    @PATCH("api/v1/usuarios/{usuario_id}")
    suspend fun editarUsuario(
        @Header("Authorization") token: String,
        @Path("usuario_id") usuarioId: Int,
        @Body datos: UsuarioEdicion
    ): Response<UsuarioApi>

    @POST("api/v1/usuarios/{usuario_id}/baja")
    suspend fun darBajaUsuario(
        @Header("Authorization") token: String,
        @Path("usuario_id") usuarioId: Int,
        @Body datos: UsuarioBaja
    ): Response<Unit>

    @GET("api/v1/permisos")
    suspend fun obtenerCatalogoPermisos(
        @Header("Authorization") token: String
    ): Response<List<Permiso>>

    @PUT("api/v1/usuarios/{usuario_id}/permisos/{clave}")
    suspend fun concederPermiso(
        @Header("Authorization") token: String,
        @Path("usuario_id") usuarioId: Int,
        @Path("clave") clave: String
    ): Response<Unit>

    @DELETE("api/v1/usuarios/{usuario_id}/permisos/{clave}")
    suspend fun retirarPermiso(
        @Header("Authorization") token: String,
        @Path("usuario_id") usuarioId: Int,
        @Path("clave") clave: String
    ): Response<Unit>

    @GET("api/v1/estancias/{estancia_id}/personal")
    suspend fun obtenerPersonal(
        @Header("Authorization") token: String,
        @Path("estancia_id") estanciaId: Int,
        @Query("limite") limite: Int = 100,
        @Query("offset") offset: Int = 0
    ): Response<List<PersonalApi>>

    @GET("api/v1/catalogos/tipos-personal")
    suspend fun obtenerTiposPersonal(
        @Header("Authorization") token: String
    ): Response<List<OpcionCatalogo>>

    @GET("api/v1/turno-templates")
    suspend fun obtenerTurnos(
        @Header("Authorization") token: String
    ): Response<List<TurnoApi>>

    @POST("api/v1/turno-templates")
    suspend fun crearTurno(
        @Header("Authorization") token: String,
        @Body datos: TurnoAlta
    ): Response<TurnoApi>

    @PATCH("api/v1/turno-templates/{plantilla_id}")
    suspend fun editarTurno(
        @Header("Authorization") token: String,
        @Path("plantilla_id") plantillaId: Int,
        @Body datos: TurnoAlta
    ): Response<TurnoApi>

    @DELETE("api/v1/turno-templates/{plantilla_id}")
    suspend fun eliminarTurno(
        @Header("Authorization") token: String,
        @Path("plantilla_id") plantillaId: Int
    ): Response<Unit>

    @GET("api/v1/asistencias")
    suspend fun obtenerAsistencias(
        @Header("Authorization") token: String,
        @Query("usuario_id") usuarioId: Int? = null,
        @Query("limite") limite: Int = 100,
        @Query("offset") offset: Int = 0
    ): Response<List<AsistenciaApi>>

    @POST("api/v1/asistencias")
    suspend fun programarAsistencia(
        @Header("Authorization") token: String,
        @Body datos: AsistenciaAlta
    ): Response<AsistenciaApi>

    @GET("api/v1/estancias/{estancia_id}/codigo-asistencia")
    suspend fun obtenerCodigoAsistencia(
        @Header("Authorization") token: String,
        @Path("estancia_id") estanciaId: Int
    ): Response<CodigoVigente>

    @POST("api/v1/asistencias/{asistencia_id}/entrada")
    suspend fun registrarEntrada(
        @Header("Authorization") token: String,
        @Path("asistencia_id") asistenciaId: Int,
        @Body datos: DatosMarca
    ): Response<AsistenciaApi>

    @POST("api/v1/asistencias/{asistencia_id}/salida")
    suspend fun registrarSalida(
        @Header("Authorization") token: String,
        @Path("asistencia_id") asistenciaId: Int,
        @Body datos: DatosMarca
    ): Response<AsistenciaApi>

    @POST("api/v1/asistencias/{asistencia_id}/entrada")
    suspend fun sincronizarEntrada(
        @Header("Authorization") token: String,
        @Path("asistencia_id") asistenciaId: Int,
        @Body datos: DatosMarcaOffline
    ): Response<AsistenciaApi>

    @POST("api/v1/asistencias/{asistencia_id}/salida")
    suspend fun sincronizarSalida(
        @Header("Authorization") token: String,
        @Path("asistencia_id") asistenciaId: Int,
        @Body datos: DatosMarcaOffline
    ): Response<AsistenciaApi>

    @PATCH("api/v1/asistencias/{asistencia_id}")
    suspend fun registrarMarcaManual(
        @Header("Authorization") token: String,
        @Path("asistencia_id") asistenciaId: Int,
        @Body datos: Map<String, String>
    ): Response<AsistenciaApi>

    @GET("api/v1/catalogos/tipos-incidente")
    suspend fun obtenerTiposIncidente(
        @Header("Authorization") token: String
    ): Response<List<OpcionCatalogo>>

    @GET("api/v1/catalogos/tipos-solicitud")
    suspend fun obtenerTiposSolicitud(
        @Header("Authorization") token: String
    ): Response<List<OpcionCatalogo>>

    @GET("api/v1/incidentes")
    suspend fun obtenerIncidentes(
        @Header("Authorization") token: String,
        @Query("limite") limite: Int = 100,
        @Query("offset") offset: Int = 0
    ): Response<List<IncidenteApi>>

    @POST("api/v1/incidentes")
    suspend fun crearIncidente(
        @Header("Authorization") token: String,
        @Body datos: IncidenteAlta
    ): Response<IncidenteApi>

    @PATCH("api/v1/incidentes/{incidente_id}/estado")
    suspend fun cambiarEstadoIncidente(
        @Header("Authorization") token: String,
        @Path("incidente_id") incidenteId: String,
        @Body datos: IncidenteEstado
    ): Response<IncidenteApi>

    @GET("api/v1/solicitudes")
    suspend fun obtenerSolicitudes(
        @Header("Authorization") token: String,
        @Query("limite") limite: Int = 100,
        @Query("offset") offset: Int = 0
    ): Response<List<SolicitudApi>>

    @POST("api/v1/solicitudes")
    suspend fun crearSolicitud(
        @Header("Authorization") token: String,
        @Body datos: SolicitudAlta
    ): Response<SolicitudApi>

    @POST("api/v1/solicitudes/{solicitud_id}/aprobar")
    suspend fun aprobarSolicitud(
        @Header("Authorization") token: String,
        @Path("solicitud_id") solicitudId: String,
        @Body datos: SolicitudResolucion
    ): Response<SolicitudApi>

    @POST("api/v1/solicitudes/{solicitud_id}/rechazar")
    suspend fun rechazarSolicitud(
        @Header("Authorization") token: String,
        @Path("solicitud_id") solicitudId: String,
        @Body datos: SolicitudResolucion
    ): Response<SolicitudApi>

    @GET("api/v1/daily-task-sets")
    suspend fun obtenerConjuntoDiario(
        @Header("Authorization") token: String,
        @Query("fecha") fecha: String
    ): Response<ConjuntoDiarioApi>

    @POST("api/v1/daily-task-sets")
    suspend fun crearConjuntoDiario(
        @Header("Authorization") token: String,
        @Body datos: ConjuntoDiarioAlta
    ): Response<ConjuntoDiarioApi>

    @POST("api/v1/tasks")
    suspend fun crearTarea(
        @Header("Authorization") token: String,
        @Body datos: TareaAlta
    ): Response<TareaApi>

    @DELETE("api/v1/tasks/{id}")
    suspend fun eliminarTarea(
        @Header("Authorization") token: String,
        @Path("id") tareaId: Int
    ): Response<Unit>

    @PATCH("api/v1/tasks/{id}/completado")
    suspend fun cambiarCompletado(
        @Header("Authorization") token: String,
        @Path("id") tareaId: Int,
        @Body datos: TareaCompletado
    ): Response<TareaApi>

    @GET("api/v1/asistencias/{id}/tasks")
    suspend fun obtenerTareasAsistencia(
        @Header("Authorization") token: String,
        @Path("id") asistenciaId: Int
    ): Response<List<TareaApi>>

    @GET("api/v1/estancias")
    suspend fun obtenerEstancias(
        @Header("Authorization") token: String,
        @Query("limite") limite: Int = 100,
        @Query("offset") offset: Int = 0
    ): Response<List<EstanciaApi>>

    @GET("api/v1/presidencia/resumen")
    suspend fun obtenerResumenPresidencia(
        @Header("Authorization") token: String
    ): Response<ResumenPresidenciaApi>

    @GET("api/v1/presidencia/estadisticas/asistencia")
    suspend fun obtenerEstadisticasAsistencia(
        @Header("Authorization") token: String,
        @Query("desde") desde: String,
        @Query("hasta") hasta: String,
        @Query("estancia_id") estanciaId: Int? = null
    ): Response<EstadisticasAsistenciaApi>

    @GET("api/v1/presidencia/estadisticas/personal")
    suspend fun obtenerEstadisticasPersonal(
        @Header("Authorization") token: String,
        @Query("desde") desde: String,
        @Query("hasta") hasta: String,
        @Query("estancia_id") estanciaId: Int? = null
    ): Response<EstadisticasPersonalApi>

    @GET("api/v1/presidencia/reportes/personal")
    suspend fun obtenerReportePersonal(
        @Header("Authorization") token: String,
        @Query("desde") desde: String,
        @Query("hasta") hasta: String,
        @Query("tipo") tipo: String? = null,
        @Query("origen_id") origenId: Int? = null,
        @Query("destino_id") destinoId: Int? = null
    ): Response<ReportePersonalApi>

    @GET("api/v1/presidencia/reportes/personal.csv")
    suspend fun exportarReportePersonal(
        @Header("Authorization") token: String,
        @Query("desde") desde: String,
        @Query("hasta") hasta: String,
        @Query("tipo") tipo: String? = null,
        @Query("origen_id") origenId: Int? = null,
        @Query("destino_id") destinoId: Int? = null
    ): Response<ResponseBody>

    @GET("api/v1/ausencias")
    suspend fun obtenerAusencias(
        @Header("Authorization") token: String,
        @Query("limite") limite: Int = 100,
        @Query("offset") offset: Int = 0
    ): Response<List<AusenciaApi>>

    @POST("api/v1/ausencias")
    suspend fun crearAusencia(
        @Header("Authorization") token: String,
        @Body datos: AusenciaAlta
    ): Response<AusenciaApi>

}