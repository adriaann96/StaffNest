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
fun DetalleEstancia(
    estanciaId: Int,
    regresar: () -> Unit,
    abrirSala: (Int) -> Unit
) {
    val estancia = rememberConsulta {
        peticion { token ->
            RetrofitClient.api.obtenerEstancia(token, estanciaId)
        }
    }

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

        ContenidoConsulta(estancia) { datos ->
            Text(
                text = datos.nombre,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            val direccion = listOfNotNull(
                datos.calle,
                datos.numero_exterior,
                datos.colonia,
                datos.municipio,
                datos.estado,
                datos.codigo_postal
            ).filter { it.isNotBlank() }.joinToString(", ")

            if (direccion.isNotBlank()) {
                Text(direccion)
            }
        }

        Text(
            text = "Salas",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        ContenidoConsulta(salas) { lista ->
            ListaSalas(
                salas = lista,
                personal = personal.datos,
                verSala = abrirSala
            )
        }

        Text(
            text = "Personal",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        ContenidoConsulta(personal) { lista ->
            Text("Personal registrado: ${lista.size}")

            if (lista.isEmpty()) {
                Text("No hay personal registrado.")
            }

            lista.forEach { empleado ->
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