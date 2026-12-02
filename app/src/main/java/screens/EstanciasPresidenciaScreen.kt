package com.example.staffnest.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.consultarPaginas
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberConsulta

@Composable
fun EstanciasPresidencia(
    abrirEstancia: (Int) -> Unit
) {
    var buscar by rememberSaveable { mutableStateOf("") }

    val resumen = rememberConsulta {
        peticion { token ->
            RetrofitClient.api.obtenerResumenPresidencia(token)
        }
    }

    val estancias = rememberConsulta {
        consultarPaginas { token, limite, offset ->
            RetrofitClient.api.obtenerEstancias(token, limite, offset)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Resumen general",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        ContenidoConsulta(resumen) { datos ->
            val totales = datos.cobertura.totales

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Personal presente en salas: ${totales.presentes}")
                    Text("Personal programado en salas: ${totales.programados}")
                    Text("Personal requerido: ${totales.requerido}")
                    Text("Salas con déficit: ${datos.salasConDeficit}")
                    Text("Solicitudes pendientes: ${datos.solicitudesPendientes}")
                    Text("Incidentes abiertos: ${datos.incidentesAbiertos}")
                    Text("Incidentes en revisión: ${datos.incidentesEnRevision}")
                }
            }
        }

        Text(
            text = "Estancias",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = buscar,
            onValueChange = { buscar = it },
            label = { Text("Buscar estancia") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        ContenidoConsulta(estancias) { lista ->
            val filtradas = lista.filter {
                it.nombre.contains(buscar, ignoreCase = true)
            }

            if (filtradas.isEmpty()) {
                Text("No se encontraron estancias.")
            }

            filtradas.forEach { estancia ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { abrirEstancia(estancia.id) }
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            estancia.nombre,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        val salas = resumen.datos?.cobertura?.salas
                            ?.filter { it.estanciaId == estancia.id }

                        if (salas != null) {
                            Text("Salas: ${salas.size}")
                            Text("Personal presente: ${salas.sumOf { it.presentes }}")
                            Text("Salas con déficit: ${salas.count { it.faltantes > 0 }}")
                        }
                    }
                }
            }
        }
    }
}