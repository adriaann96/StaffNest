package com.example.staffnest.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.nombreCatalogo
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberConsulta

@Composable
fun PersonalPresidencia() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Estadísticas de personal",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        FiltrosPresidencia { desde, hasta, estanciaId ->

            val consulta = rememberConsulta {
                peticion { token ->
                    RetrofitClient.api.obtenerEstadisticasPersonal(
                        token, desde, hasta, estanciaId
                    )
                }
            }

            ContenidoConsulta(consulta) { datos ->
                val totales = datos.totales

                Text(
                    text = "Movimientos del periodo",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TarjetaEstadisticaPresidencia(
                        "Altas",
                        totales.altas.toString(),
                        Modifier.weight(1f)
                    )

                    TarjetaEstadisticaPresidencia(
                        "Bajas",
                        totales.bajas.toString(),
                        Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TarjetaEstadisticaPresidencia(
                        "Traslados",
                        totales.traslados.toString(),
                        Modifier.weight(1f)
                    )

                    TarjetaEstadisticaPresidencia(
                        "Reingresos",
                        totales.reingresos.toString(),
                        Modifier.weight(1f)
                    )
                }

                Text(
                    text = "Distribución actual",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val distribucion = datos.distribucionActual

                        Text(
                            "Total: ${distribucion.sumOf { it.total }}",
                            fontWeight = FontWeight.Bold
                        )

                        val porRol = distribucion.groupBy { it.rol }

                        porRol.forEach { (rol, grupos) ->
                            Text(
                                "${nombreCatalogo(rol)}: ${grupos.sumOf { it.total }}"
                            )
                        }

                        if (distribucion.isEmpty()) {
                            Text("No hay personal registrado.")
                        }
                    }
                }

                Text(
                    text = "Causas de baja",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                if (datos.causasBaja.isEmpty()) {
                    Text("No hay bajas registradas en este periodo.")
                }

                datos.causasBaja.forEach { causa ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                causa.causa ?: "Sin causa registrada",
                                fontWeight = FontWeight.Bold
                            )
                            Text("Total: ${causa.total}")
                        }
                    }
                }
            }
        }
    }
}