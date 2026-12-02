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