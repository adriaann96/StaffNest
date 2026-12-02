package com.example.staffnest.model

import com.google.gson.annotations.SerializedName

data class TareaApi(
    val id: Int,
    val nombre: String,
    val descripcion: String?,
    val orden: Int,
    val completado: Boolean
)

data class ConjuntoDiarioApi(
    val id: Int,
    @SerializedName("estancia_id")
    val estanciaId: Int,
    val fecha: String,
    val titulo: String?,
    val texto: String?,
    val tareas: List<TareaApi>
)

data class ConjuntoDiarioAlta(
    val fecha: String,
    val titulo: String
)

data class TareaAlta(
    @SerializedName("daily_task_set_id")
    val dailyTaskSetId: Int,
    val nombre: String,
    val descripcion: String?
)

data class TareaCompletado(
    val completado: Boolean
)