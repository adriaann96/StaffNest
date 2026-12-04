package com.example.staffnest.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.consultarPersonal
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberConsulta


@Composable
fun DetalleSala(
    estanciaId: Int,
    salaId: Int,
    regresar: () -> Unit
) {
    val salas = rememberConsulta {
        peticion { token ->
            RetrofitClient.api.obtenerSalas(token, estanciaId)
        }
    }

    val personal = rememberConsulta {
        consultarPersonal(estanciaId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = regresar) {
            Text("Regresar")
        }

        ContenidoConsulta(salas) { lista ->
            val sala = lista.firstOrNull { it.id == salaId }

            if (sala == null) {
                Text("Sala no encontrada.")
            } else {
                Text(
                    sala.nombre,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Text("Personal requerido: ${sala.min_personal_requerido ?: "-"}")
            }
        }

        ContenidoConsulta(personal) { lista ->
            val asignados = lista.filter {
                it.sala_id == salaId && it.estatus !in listOf("baja", "transferido")
            }

            Text("Personal asignado: ${asignados.size}")
            Text("Personal presente: ${asignados.count { it.disponibilidad == "en_turno" }}")

            if (asignados.isEmpty()) {
                Text("No hay personal asignado.")
            }

            asignados.forEach { empleado ->
                TarjetaPersonal(
                    empleado = empleado,
                    puedeEditar = false,
                    gestionarPermisos = false,
                    editar = {},
                    permisos = {}
                )
            }
        }
    }
}