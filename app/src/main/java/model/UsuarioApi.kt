package com.example.staffnest.model

data class UsuarioApi(
    val id: Int,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val rol: String,
    val estatus: String,
    val estancia_id: Int?,
    val sala_id: Int?,
    val tipo_personal_id: Int?,
    val turno_template_id: Int?
)

data class UsuarioAlta(
    val nombre: String,
    val apellido: String,
    val correo: String,
    val rol: String
)

data class UsuarioEdicion(
    val nombre: String? = null,
    val apellido: String? = null,
    val tipo_personal_id: Int? = null,
    val sala_id: Int? = null,
    val turno_template_id: Int? = null
)

class AltaRespuesta(
    val usuario: UsuarioApi,
    val password_inicial: String
)

data class UsuarioBaja(
    val causa: String,
    val detalle: String? = null
)