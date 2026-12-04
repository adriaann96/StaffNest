package com.example.staffnest.model

import com.google.gson.annotations.SerializedName

data class TurnoApi(
    val id: Int,
    val nombre: String,
    @SerializedName("estancia_id")
    val estanciaId: Int,
    @SerializedName("hora_inicio")
    val horaInicio: String,
    @SerializedName("hora_fin")
    val horaFin: String,
    @SerializedName("tolerancia_inicio")
    val toleranciaInicio: Int,
    @SerializedName("tolerancia_fin")
    val toleranciaFin: Int
)

data class TurnoAlta(
    val nombre: String,
    @SerializedName("hora_inicio")
    val horaInicio: String,
    @SerializedName("hora_fin")
    val horaFin: String,
    @SerializedName("tolerancia_inicio")
    val toleranciaInicio: Int,
    @SerializedName("tolerancia_fin")
    val toleranciaFin: Int
)

data class AsistenciaApi(
    val id: Int,
    @SerializedName("usuario_id")
    val usuarioId: Int,
    @SerializedName("estancia_id")
    val estanciaId: Int,
    @SerializedName("turno_template_id")
    val turnoTemplateId: Int?,
    @SerializedName("task_set_template_id")
    val taskSetTemplateId: Int?,
    @SerializedName("nombre_turno")
    val nombreTurno: String,
    @SerializedName("inicio_programado")
    val inicioProgramado: String,
    @SerializedName("fin_programado")
    val finProgramado: String,
    @SerializedName("tolerancia_inicio")
    val toleranciaInicio: Int,
    @SerializedName("tolerancia_fin")
    val toleranciaFin: Int,
    val entrada: String?,
    val salida: String?,
    @SerializedName("estatus_entrada")
    val estatusEntrada: String?
)

data class AsistenciaAlta(
    @SerializedName("usuario_id")
    val usuarioId: Int,
    val fecha: String,
    @SerializedName("turno_template_id")
    val turnoTemplateId: Int
)

class DatosMarca(
    val codigo: String,
    val latitud: Double,
    val longitud: Double
)

data class DatosMarcaOffline(
    @SerializedName("ocurrido_en")
    val ocurridoEn: String,
    val latitud: Double,
    val longitud: Double
)

class CodigoVigente(
    val codigo: String,
    @SerializedName("valido_desde")
    val validoDesde: String,
    @SerializedName("valido_hasta")
    val validoHasta: String
)
