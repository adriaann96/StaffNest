package com.example.staffnest.model

data class EstanciaApi(
    val id: Int,
    val nombre: String,
    val calle: String?,
    val numero_exterior: String?,
    val colonia: String?,
    val codigo_postal: String?,
    val ciudad: String?,
    val municipio: String?,
    val estado: String?
)

data class SalaApi(
    val id: Int,
    val nombre: String,
    val min_personal_requerido: Int?
)