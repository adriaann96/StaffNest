package com.example.staffnest.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import com.google.gson.annotations.SerializedName

@Entity(tableName = "estancia")
data class EstanciaLocal(
    @PrimaryKey val id: Int,
    val nombre: String,
    val calle: String?,
    @SerializedName("numero_exterior")
    @ColumnInfo(name = "numero_exterior")
    val numeroExterior: String?,
    val colonia: String?,
    @SerializedName("codigo_postal")
    @ColumnInfo(name = "codigo_postal")
    val codigoPostal: String?,
    val ciudad: String?,
    val municipio: String?,
    val estado: String?,
    val activo: Boolean,
    val latitud: Double,
    val longitud: Double,
    @ColumnInfo(defaultValue = "1")
    val visible: Boolean = true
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
    @SerializedName("estancia_id")
    @ColumnInfo(name = "estancia_id")
    val estanciaId: Int,
    val nombre: String,
    @SerializedName("min_personal_requerido")
    @ColumnInfo(name = "min_personal_requerido")
    val minPersonalRequerido: Int,
    @ColumnInfo(defaultValue = "1")
    val visible: Boolean = true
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
    @SerializedName("tipo_personal_nombre")
    @ColumnInfo(name = "tipo_personal_nombre")
    val tipoPersonalNombre: String?,
    @SerializedName("estancia_id")
    @ColumnInfo(name = "estancia_id")
    val estanciaId: Int?,
    @SerializedName("sala_id")
    @ColumnInfo(name = "sala_id")
    val salaId: Int?,
    @ColumnInfo(defaultValue = "1")
    val visible: Boolean = true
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
    @SerializedName("usuario_id")
    @ColumnInfo(name = "usuario_id")
    val usuarioId: Int,
    @SerializedName("sesion_expira_en")
    @ColumnInfo(name = "sesion_expira_en")
    val sesionExpiraEn: String,
    @SerializedName("ultima_actualizacion_en")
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
    @SerializedName("usuario_id")
    @ColumnInfo(name = "usuario_id")
    val usuarioId: Int,
    @SerializedName("estancia_id")
    @ColumnInfo(name = "estancia_id")
    val estanciaId: Int,
    @SerializedName("nombre_turno")
    @ColumnInfo(name = "nombre_turno")
    val nombreTurno: String,
    @SerializedName("inicio_programado")
    @ColumnInfo(name = "inicio_programado")
    val inicioProgramado: String,
    @SerializedName("fin_programado")
    @ColumnInfo(name = "fin_programado")
    val finProgramado: String,
    val entrada: String?,
    val salida: String?,
    @SerializedName("estatus_entrada")
    @ColumnInfo(name = "estatus_entrada")
    val estatusEntrada: String?,
    @ColumnInfo(defaultValue = "1")
    val visible: Boolean = true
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
    @SerializedName("asistencia_id")
    @ColumnInfo(name = "asistencia_id")
    val asistenciaId: Int,
    @SerializedName("registrado_por_id")
    @ColumnInfo(name = "registrado_por_id")
    val registradoPorId: Int,
    val tipo: String,
    @SerializedName("ocurrido_en")
    @ColumnInfo(name = "ocurrido_en")
    val ocurridoEn: String,
    val latitud: Double? = null,
    val longitud: Double? = null,
    @SerializedName("estado_sync")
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
    @SerializedName("asistencia_id")
    @ColumnInfo(name = "asistencia_id")
    val asistenciaId: Int,
    @SerializedName("creado_por_id")
    @ColumnInfo(name = "creado_por_id")
    val creadoPorId: Int,
    val titulo: String,
    val contenido: String,
    @SerializedName("creado_en")
    @ColumnInfo(name = "creado_en")
    val creadoEn: String,
    @SerializedName("estado_sync")
    @ColumnInfo(
        name = "estado_sync",
        defaultValue = "'pendiente'"
    )
    val estadoSync: String = "pendiente",
    @SerializedName("motivo_rechazo")
    @ColumnInfo(name = "motivo_rechazo")
    val motivoRechazo: String?,
    @ColumnInfo(defaultValue = "1")
    val visible: Boolean = true
)