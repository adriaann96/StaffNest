package com.example.staffnest.model

import com.google.gson.annotations.SerializedName

data class ResumenPresidenciaApi(
    val corte: String,
    val cobertura: CoberturaApi,
    @SerializedName("salas_con_deficit")
    val salasConDeficit: Int,
    @SerializedName("solicitudes_pendientes")
    val solicitudesPendientes: Int,
    @SerializedName("incidentes_abiertos")
    val incidentesAbiertos: Int,
    @SerializedName("incidentes_en_revision")
    val incidentesEnRevision: Int
)

data class CoberturaApi(
    val totales: TotalesCoberturaApi,
    val salas: List<CoberturaSalaApi>
)

data class TotalesCoberturaApi(
    val requerido: Int,
    val programados: Int,
    val presentes: Int,
    val faltantes: Int,
    @SerializedName("porcentaje_cobertura")
    val porcentajeCobertura: Double?
)

data class CoberturaSalaApi(
    @SerializedName("sala_id")
    val salaId: Int,
    @SerializedName("estancia_id")
    val estanciaId: Int,
    val nombre: String,
    val requerido: Int,
    val programados: Int,
    val presentes: Int,
    val faltantes: Int
)

data class EstadisticasAsistenciaApi(
    val desde: String,
    val hasta: String,
    val totales: MetricasAsistenciaApi
)

data class MetricasAsistenciaApi(
    val concluidos: Int,
    val evaluables: Int,
    val asistidos: Int,
    val ausentes: Int,
    @SerializedName("excluidos_por_ausencia")
    val excluidosPorAusencia: Int,
    @SerializedName("sin_entrada_sin_clasificar")
    val sinEntradaSinClasificar: Int,
    @SerializedName("sin_salida")
    val sinSalida: Int,
    @SerializedName("retrasos_brutos")
    val retrasosBrutos: Int,
    @SerializedName("retrasos_justificados")
    val retrasosJustificados: Int,
    @SerializedName("retrasos_sin_justificar")
    val retrasosSinJustificar: Int,
    @SerializedName("salidas_anticipadas")
    val salidasAnticipadas: Int,
    @SerializedName("tasa_asistencia")
    val tasaAsistencia: Double?,
    @SerializedName("tasa_ausentismo")
    val tasaAusentismo: Double?
)

data class EstadisticasPersonalApi(
    val desde: String,
    val hasta: String,
    val totales: ConteoMovimientosApi,
    @SerializedName("causas_baja")
    val causasBaja: List<CausaBajaApi>,
    @SerializedName("distribucion_actual")
    val distribucionActual: List<DistribucionPersonalApi>
)

data class ConteoMovimientosApi(
    val altas: Int,
    val bajas: Int,
    val traslados: Int,
    val reingresos: Int
)

data class CausaBajaApi(
    val causa: String?,
    val total: Int
)

data class DistribucionPersonalApi(
    @SerializedName("estancia_id")
    val estanciaId: Int?,
    val rol: String,
    @SerializedName("tipo_personal_id")
    val tipoPersonalId: Int?,
    val total: Int
)

data class ReportePersonalApi(
    val total: Int,
    val filas: List<MovimientoPersonalApi>
)

data class MovimientoPersonalApi(
    val id: Int,
    val tipo: String,
    @SerializedName("usuario_id")
    val usuarioId: Int,
    @SerializedName("actor_usuario_id")
    val actorUsuarioId: Int?,
    @SerializedName("ocurrido_en")
    val ocurridoEn: String,
    @SerializedName("origen_id")
    val origenId: Int?,
    @SerializedName("destino_id")
    val destinoId: Int?,
    val causa: String?
)