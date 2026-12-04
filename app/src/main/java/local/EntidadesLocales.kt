package com.example.staffnest.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(tableName = "estancia")
data class EstanciaLocal(
    @PrimaryKey val id: Int,
    val nombre: String,
    val calle: String?,
    @ColumnInfo(name = "numero_exterior")
    val numeroExterior: String?,
    val colonia: String?,
    @ColumnInfo(name = "codigo_postal")
    val codigoPostal: String?,
    val ciudad: String?,
    val municipio: String?,
    val estado: String?,
    val activo: Boolean,
    val latitud: Double,
    val longitud: Double
)

@Entity(
    tableName = "sala",
    foreignKeys = [
        ForeignKey(
            entity = EstanciaLocal::class,
            parentColumns = ["id"],
            childColumns = ["estancia_id"]
        )
    ],
    indices = [Index("estancia_id")]
)
data class SalaLocal(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "estancia_id")
    val estanciaId: Int,
    val nombre: String,
    @ColumnInfo(name = "min_personal_requerido")
    val minPersonalRequerido: Int
)

@Entity(
    tableName = "usuario",
    foreignKeys = [
        ForeignKey(
            entity = EstanciaLocal::class,
            parentColumns = ["id"],
            childColumns = ["estancia_id"]
        ),
        ForeignKey(
            entity = SalaLocal::class,
            parentColumns = ["id"],
            childColumns = ["sala_id"]
        )
    ],
    indices = [
        Index("estancia_id"),
        Index("sala_id")
    ]
)
data class UsuarioLocal(
    @PrimaryKey val id: Int,
    val nombre: String,
    val apellido: String,
    val correo: String?,
    val rol: String,
    val estatus: String,
    @ColumnInfo(name = "tipo_personal_nombre")
    val tipoPersonalNombre: String?,
    @ColumnInfo(name = "estancia_id")
    val estanciaId: Int?,
    @ColumnInfo(name = "sala_id")
    val salaId: Int?
)

@Entity(
    tableName = "contexto_local",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioLocal::class,
            parentColumns = ["id"],
            childColumns = ["usuario_id"]
        )
    ],
    indices = [Index("usuario_id")]
)
data class ContextoLocal(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "usuario_id")
    val usuarioId: Int,
    @ColumnInfo(name = "sesion_expira_en")
    val sesionExpiraEn: String,
    @ColumnInfo(name = "ultima_actualizacion_en")
    val ultimaActualizacionEn: String?
)

@Entity(tableName = "permiso_local")
data class PermisoLocal(
    @PrimaryKey val clave: String
)

@Entity(
    tableName = "asistencia",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioLocal::class,
            parentColumns = ["id"],
            childColumns = ["usuario_id"]
        ),
        ForeignKey(
            entity = EstanciaLocal::class,
            parentColumns = ["id"],
            childColumns = ["estancia_id"]
        )
    ],
    indices = [
        Index(
            value = ["usuario_id", "inicio_programado"],
            name = "ix_asistencia_usuario_inicio"
        ),
        Index(
            value = ["estancia_id", "inicio_programado"],
            name = "ix_asistencia_estancia_inicio"
        )
    ]
)
data class AsistenciaLocal(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "usuario_id")
    val usuarioId: Int,
    @ColumnInfo(name = "estancia_id")
    val estanciaId: Int,
    @ColumnInfo(name = "nombre_turno")
    val nombreTurno: String,
    @ColumnInfo(name = "inicio_programado")
    val inicioProgramado: String,
    @ColumnInfo(name = "fin_programado")
    val finProgramado: String,
    val entrada: String?,
    val salida: String?,
    @ColumnInfo(name = "estatus_entrada")
    val estatusEntrada: String?
)

@Entity(
    tableName = "marca_provisional",
    foreignKeys = [
        ForeignKey(
            entity = AsistenciaLocal::class,
            parentColumns = ["id"],
            childColumns = ["asistencia_id"]
        ),
        ForeignKey(
            entity = UsuarioLocal::class,
            parentColumns = ["id"],
            childColumns = ["registrado_por_id"]
        )
    ],
    indices = [
        Index("asistencia_id"),
        Index("registrado_por_id")
    ]
)
data class MarcaProvisional(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "asistencia_id")
    val asistenciaId: Int,
    @ColumnInfo(name = "registrado_por_id")
    val registradoPorId: Int,
    val tipo: String,
    @ColumnInfo(name = "ocurrido_en")
    val ocurridoEn: String,
    @ColumnInfo(
        name = "estado_sync",
        defaultValue = "'pendiente'"
    )
    val estadoSync: String = "pendiente"
)

@Entity(
    tableName = "bitacora",
    foreignKeys = [
        ForeignKey(
            entity = AsistenciaLocal::class,
            parentColumns = ["id"],
            childColumns = ["asistencia_id"]
        ),
        ForeignKey(
            entity = UsuarioLocal::class,
            parentColumns = ["id"],
            childColumns = ["creado_por_id"]
        )
    ],
    indices = [
        Index(value = ["asistencia_id"], unique = true),
        Index("creado_por_id")
    ]
)
data class BitacoraLocal(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "asistencia_id")
    val asistenciaId: Int,
    @ColumnInfo(name = "creado_por_id")
    val creadoPorId: Int,
    val titulo: String,
    val contenido: String,
    @ColumnInfo(name = "creado_en")
    val creadoEn: String,
    @ColumnInfo(
        name = "estado_sync",
        defaultValue = "'pendiente'"
    )
    val estadoSync: String = "pendiente",
    @ColumnInfo(name = "motivo_rechazo")
    val motivoRechazo: String?
)