package com.example.staffnest.model

import com.google.gson.annotations.SerializedName

data class IncidenteApi(
    val id: String,
    @SerializedName("estancia_id")
    val estanciaId: Int,
    @SerializedName("tipo_incidente_id")
    val tipoIncidenteId: Int,
    @SerializedName("usuario_reportado_id")
    val usuarioReportadoId: Int?,
    @SerializedName("sala_id")
    val salaId: Int?,
    val titulo: String,
    val descripcion: String,
    val estatus: String?,
    @SerializedName("creado_en")
    val creadoEn: String,
    val resolucion: String?
)

data class IncidenteAlta(
    @SerializedName("tipo_incidente_id")
    val tipoIncidenteId: Int,
    val titulo: String,
    val descripcion: String,
    @SerializedName("sala_id")
    val salaId: Int? = null,
    @SerializedName("usuario_reportado_id")
    val usuarioReportadoId: Int? = null
)

data class IncidenteEstado(
    val estatus: String,
    val resolucion: String? = null
)

data class SolicitudApi(
    val id: String,
    @SerializedName("usuario_id")
    val usuarioId: Int,
    @SerializedName("tipo_solicitud_id")
    val tipoSolicitudId: Int,
    val estatus: String,
    val motivo: String,
    val detalles: Map<String, Any>,
    @SerializedName("creada_en")
    val creadaEn: String,
    @SerializedName("comentario_resolucion")
    val comentarioResolucion: String?
)

data class SolicitudAlta(
    @SerializedName("tipo_solicitud_id")
    val tipoSolicitudId: Int,
    val motivo: String,
    val detalles: Map<String, Any>
)

data class SolicitudResolucion(
    val comentario: String
)

data class AusenciaApi(
    val id: Int,
    @SerializedName("usuario_id")
    val usuarioId: Int,
    val tipo: String,
    @SerializedName("fecha_inicio")
    val fechaInicio: String,
    @SerializedName("fecha_fin")
    val fechaFin: String,
    @SerializedName("solicitud_id")
    val solicitudId: String?
)

data class AusenciaAlta(
    @SerializedName("usuario_id")
    val usuarioId: Int,
    val tipo: String,
    @SerializedName("fecha_inicio")
    val fechaInicio: String,
    @SerializedName("fecha_fin")
    val fechaFin: String
)