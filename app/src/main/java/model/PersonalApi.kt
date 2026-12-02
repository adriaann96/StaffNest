package com.example.staffnest.model

data class PersonalApi(
    val id: Int,
    val nombre: String,
    val apellido: String,
    val rol: String,
    val estatus: String,
    val estancia_id: Int,
    val sala_id: Int?,
    val tipo_personal_id: Int?,
    val turno_default_id: Int?,
    val turno: TurnoPersonal?,
    val turno_distinto_del_default: Boolean?,
    val disponibilidad: String,
    val motivo: String
)

data class TurnoPersonal(
    val id: Int,
    val turno_template_id: Int?,
    val nombre_turno: String,
    val inicio_programado: String,
    val fin_programado: String
)

data class OpcionCatalogo(
    val id: Int,
    val nombre: String
)