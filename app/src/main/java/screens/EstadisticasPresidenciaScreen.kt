package com.example.staffnest.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.listaEstanciasPresidencia
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.TextButton
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.consultarPaginas
import com.example.staffnest.network.fechaActual
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberConsulta
import java.util.Locale

@Composable
fun EstadisticasPresidencia() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Estadísticas de asistencia",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        FiltrosPresidencia { desde, hasta, estanciaId ->

            val consulta = rememberConsulta {
                peticion { token ->
                    RetrofitClient.api.obtenerEstadisticasAsistencia(
                        token, desde, hasta, estanciaId
                    )
                }
            }

            ContenidoConsulta(consulta) { datos ->
                val totales = datos.totales

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TarjetaEstadisticaPresidencia(
                        "Tasa de asistencia",
                        formatearPorcentaje(totales.tasaAsistencia),
                        Modifier.weight(1f)
                    )

                    TarjetaEstadisticaPresidencia(
                        "Tasa de ausentismo",
                        formatearPorcentaje(totales.tasaAusentismo),
                        Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TarjetaEstadisticaPresidencia(
                        "Asistencias",
                        totales.asistidos.toString(),
                        Modifier.weight(1f)
                    )

                    TarjetaEstadisticaPresidencia(
                        "Ausencias",
                        totales.ausentes.toString(),
                        Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TarjetaEstadisticaPresidencia(
                        "Retrasos justificados",
                        totales.retrasosJustificados.toString(),
                        Modifier.weight(1f)
                    )

                    TarjetaEstadisticaPresidencia(
                        "Retrasos sin justificar",
                        totales.retrasosSinJustificar.toString(),
                        Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TarjetaEstadisticaPresidencia(
                        "Salidas anticipadas",
                        totales.salidasAnticipadas.toString(),
                        Modifier.weight(1f)
                    )

                    TarjetaEstadisticaPresidencia(
                        "Turnos sin salida",
                        totales.sinSalida.toString(),
                        Modifier.weight(1f)
                    )
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Información adicional",
                            fontWeight = FontWeight.Bold
                        )

                        Text("Turnos concluidos: ${totales.concluidos}")
                        Text("Turnos evaluables: ${totales.evaluables}")
                        Text("Retrasos totales: ${totales.retrasosBrutos}")
                        Text("Excluidos por ausencia autorizada: ${totales.excluidosPorAusencia}")
                        Text("Sin entrada y sin clasificar: ${totales.sinEntradaSinClasificar}")
                    }
                }

                if (totales.evaluables == 0) {
                    Text("No hay registros evaluables para este periodo.")
                }
            }
        }
    }
}

@Composable
fun FiltrosPresidencia(
    contenido: @Composable (String, String, Int?) -> Unit
) {
    var periodo by rememberSaveable {
        mutableStateOf("Últimos 30 días")
    }

    var estanciaId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    val estancias = rememberConsulta {
        consultarPaginas { token, limite, offset ->
            RetrofitClient.api.obtenerEstancias(token, limite, offset)
        }
    }

    SelectorPersonal(
        titulo = periodo,
        opciones = listOf(
            "Hoy",
            "Últimos 7 días",
            "Últimos 30 días",
            "Últimos 90 días",
            "Últimos 6 meses"
        ),
        seleccionar = { periodo = it }
    )

    val lista = estancias.datos

    if (lista != null) {
        SelectorPersonal(
            titulo = lista.firstOrNull {
                it.id == estanciaId
            }?.nombre ?: "Todas las estancias",
            opciones = listOf("Todas las estancias") + lista.map { "${it.id} - ${it.nombre}" },
            seleccionar = {
                estanciaId = it.substringBefore(" - ").toIntOrNull()
            }
        )
    } else if (!estancias.cargando) {
        Text(estancias.mensaje)
        TextButton(
            onClick = estancias.reintentar
        ) {
            Text("Reintentar")
        }
    }

    val hoy = fechaActual()

    val inicio = when (periodo) {
        "Hoy" -> hoy
        "Últimos 7 días" -> hoy.minusDays(6)
        "Últimos 90 días" -> hoy.minusDays(89)
        "Últimos 6 meses" -> hoy.minusMonths(6).plusDays(1)
        else -> hoy.minusDays(29)
    }

    key(inicio, hoy, estanciaId) {
        contenido(
            inicio.toString(),
            hoy.toString(),
            estanciaId
        )
    }
}

@Composable
fun TarjetaEstadisticaPresidencia(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(
                alpha = 0.08f
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = titulo,
                fontSize = 14.sp
            )

            Text(
                text = valor,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun formatearPorcentaje(valor: Double?): String {
    return valor?.let {
        String.format(Locale.getDefault(), "%.1f%%", it)
    } ?: "-"
}