package com.example.staffnest.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface DatosLocalesDao {

    @Upsert
    suspend fun guardarEstancias(estancias: List<EstanciaLocal>)

    @Upsert
    suspend fun guardarSalas(salas: List<SalaLocal>)

    @Upsert
    suspend fun guardarUsuarios(usuarios: List<UsuarioLocal>)

    @Upsert
    suspend fun guardarContexto(contexto: ContextoLocal)

    @Upsert
    suspend fun guardarPermisos(permisos: List<PermisoLocal>)

    @Upsert
    suspend fun guardarAsistencias(asistencias: List<AsistenciaLocal>)

    @Query("DELETE FROM permiso_local")
    suspend fun limpiarPermisos()

    @Query("SELECT * FROM contexto_local WHERE id = 1")
    suspend fun consultarContexto(): ContextoLocal?

    @Query("SELECT * FROM usuario WHERE id = :id AND visible = 1")
    suspend fun consultarUsuario(id: Int): UsuarioLocal?

    @Query("\tSELECT * FROM usuario WHERE visible = 1 ORDER BY nombre, apellido")
    suspend fun consultarUsuarios(): List<UsuarioLocal>

    @Query("SELECT * FROM estancia WHERE id = :id AND visible = 1")
    suspend fun consultarEstancia(id: Int): EstanciaLocal?

    @Query("SELECT * FROM sala WHERE estancia_id = :estanciaId AND visible = 1 ORDER BY nombre")
    suspend fun consultarSalas(estanciaId: Int): List<SalaLocal>

    @Query("SELECT clave FROM permiso_local ORDER BY clave")
    suspend fun consultarPermisos(): List<String>

    @Query("SELECT * FROM asistencia WHERE id = :id AND visible = 1")
    suspend fun consultarAsistencia(id: Int): AsistenciaLocal?


    @Query("""
        SELECT * FROM asistencia
        WHERE usuario_id = :usuarioId AND visible = 1
        ORDER BY inicio_programado
    """)
    suspend fun consultarAsistenciasUsuario(
        usuarioId: Int
    ): List<AsistenciaLocal>

    @Query("""
        SELECT * FROM asistencia
        WHERE estancia_id = :estanciaId AND visible = 1
        ORDER BY inicio_programado
    """)
    suspend fun consultarAsistenciasEstancia(estanciaId: Int): List<AsistenciaLocal>


    @Insert
    suspend fun guardarMarca(marca: MarcaProvisional): Long

    @Query("""
        SELECT * FROM marca_provisional
        WHERE estado_sync = 'pendiente'
        ORDER BY ocurrido_en, id
    """)
    suspend fun consultarMarcasPendientes(): List<MarcaProvisional>

    @Query("""
        SELECT * FROM marca_provisional
        WHERE asistencia_id = :asistenciaId
        ORDER BY ocurrido_en, id
    """)
    suspend fun consultarMarcasAsistencia(asistenciaId: Int): List<MarcaProvisional>

    @Query("""
        UPDATE marca_provisional
        SET estado_sync = 'sincronizado'
        WHERE id = :id AND estado_sync = 'pendiente'
    """)
    suspend fun confirmarMarca(id: Long): Int

    @Query("""
        UPDATE marca_provisional
        SET estado_sync = 'rechazado'
        WHERE id = :id AND estado_sync = 'pendiente'
    """)
    suspend fun rechazarMarca(id: Long): Int


    @Insert
    suspend fun guardarBitacora(bitacora: BitacoraLocal)

    @Query("""
        SELECT * FROM bitacora
        WHERE asistencia_id = :asistenciaId AND visible = 1
    """)
    suspend fun consultarBitacora(
        asistenciaId: Int
    ): BitacoraLocal?


    @Query("UPDATE estancia SET visible = 0")
    suspend fun ocultarEstancias()

    @Query("UPDATE sala SET visible = 0")
    suspend fun ocultarSalas()

    @Query("UPDATE usuario SET visible = 0")
    suspend fun ocultarUsuarios()

    @Query("UPDATE asistencia SET visible = 0")
    suspend fun ocultarAsistencias()

    @Query("UPDATE bitacora SET visible = 0")
    suspend fun ocultarBitacoras()

    @Upsert
    suspend fun actualizarBitacoras(
        bitacoras: List<BitacoraLocal>
    )

    @Query("""
        SELECT * FROM bitacora
        WHERE asistencia_id = :asistenciaId
    """)
    suspend fun consultarBitacoraGuardada(
        asistenciaId: Int
    ): BitacoraLocal?

    @Query("""
        DELETE FROM bitacora
        WHERE asistencia_id = :asistenciaId
        AND estado_sync = 'sincronizado'
    """)
    suspend fun retirarBitacoraConfirmada(
        asistenciaId: Int
    )


    @Query("""
        UPDATE asistencia
        SET entrada = :entrada,
            salida = :salida,
            estatus_entrada = :estatusEntrada
        WHERE id = :id
    """)
    suspend fun actualizarMarcasConfirmadas(
        id: Int,
        entrada: String?,
        salida: String?,
        estatusEntrada: String?
    ): Int
}