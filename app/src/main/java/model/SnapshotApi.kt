package com.example.staffnest.model

import com.example.staffnest.local.AsistenciaLocal
import com.example.staffnest.local.BitacoraLocal
import com.example.staffnest.local.ContextoLocal
import com.example.staffnest.local.EstanciaLocal
import com.example.staffnest.local.PermisoLocal
import com.example.staffnest.local.SalaLocal
import com.example.staffnest.local.UsuarioLocal
import com.google.gson.annotations.SerializedName

data class SnapshotApi(
    @SerializedName("contexto_local")
    val contextoLocal: ContextoLocal,
    @SerializedName("permiso_local")
    val permisoLocal: List<PermisoLocal>,
    val estancia: List<EstanciaLocal>,
    val sala: List<SalaLocal>,
    val usuario: List<UsuarioLocal>,
    val asistencia: List<AsistenciaLocal>,
    val bitacora: List<BitacoraLocal>
)