package com.example.staffnest.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.MovimientoPersonalApi
import com.example.staffnest.model.listaEstanciasPresidencia
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.consultarPaginas
import com.example.staffnest.network.fechaActual
import com.example.staffnest.network.formatearFechaHora
import com.example.staffnest.network.nombreCatalogo
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberConsulta
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException


@Composable
fun ReportesPresidencia() {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()

    var contenidoCsv by remember {
        mutableStateOf<ByteArray?>(null)
    }

    var exportando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    var periodo by rememberSaveable { mutableStateOf("Últimos 30 días") }

    var tipo by rememberSaveable { mutableStateOf("Todos") }

    val usuarioId = SesionActual.usuario?.id

    val guardarArchivo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val contenido = contenidoCsv
        contenidoCsv = null

        if (uri != null && contenido != null) {
            scope.launch {
                try {
                    if (SesionActual.usuario?.id != usuarioId) {
                        mensaje = "La sesión cambió."
                    } else {
                        withContext(Dispatchers.IO) {
                            val archivo = contexto.contentResolver
                                .openOutputStream(uri)
                                ?: throw IOException()

                            archivo.use { it.write(contenido) }
                        }

                        mensaje = "Reporte guardado correctamente."
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    mensaje = "No fue posible guardar el reporte."
                } finally {
                    exportando = false
                }
            }
        } else {
            exportando = false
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

    val tipoConsulta = when (tipo) {
        "Altas" -> "alta"
        "Bajas" -> "baja"
        "Traslados" -> "traslado"
        "Reingresos" -> "reingreso"
        else -> null
    }

    val desde = inicio.toString()
    val hasta = hoy.toString()

    val estancias = rememberConsulta {
        consultarPaginas { token, limite, offset ->
            RetrofitClient.api.obtenerEstancias(
                token, limite, offset
            )
        }
    }

    val nombresEstancias = estancias.datos
        ?.associate { it.id to it.nombre }
        ?: emptyMap()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Reportes",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Movimientos de personal",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        SelectorPersonal(
            titulo = periodo,
            opciones = listOf(
                "Hoy",
                "Últimos 7 días",
                "Últimos 30 días",
                "Últimos 90 días",
                "Últimos 6 meses"
            ),
            habilitado = !exportando,
            seleccionar = { periodo = it }
        )

        SelectorPersonal(
            titulo = tipo,
            opciones = listOf(
                "Todos",
                "Altas",
                "Bajas",
                "Traslados",
                "Reingresos"
            ),
            habilitado = !exportando,
            seleccionar = { tipo = it }
        )

        key(desde, hasta, tipoConsulta) {
            val consulta = rememberConsulta {
                peticion { token ->
                    RetrofitClient.api.obtenerReportePersonal(
                        token, desde, hasta, tipoConsulta
                    )
                }
            }

            ContenidoConsulta(consulta) { reporte ->
                Text("Movimientos registrados: ${reporte.total}")

                Button(
                    enabled = !exportando,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        exportando = true
                        mensaje = ""

                        scope.launch {
                            try {
                                val resultado = peticion { token ->
                                    RetrofitClient.api.exportarReportePersonal(
                                        token, desde, hasta, tipoConsulta
                                    )
                                }

                                val cuerpo = resultado.datos

                                if (resultado.exito && cuerpo != null) {
                                    contenidoCsv = withContext(Dispatchers.IO) {
                                        cuerpo.use { it.bytes() }
                                    }

                                    if (SesionActual.usuario?.id == usuarioId) {
                                        guardarArchivo.launch(
                                            "reporte-personal-$hasta.csv"
                                        )
                                    } else {
                                        contenidoCsv = null
                                        exportando = false
                                        mensaje = "La sesión cambió."
                                    }
                                } else {
                                    mensaje = resultado.mensaje
                                    exportando = false
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (_: Exception) {
                                contenidoCsv = null
                                mensaje = "No fue posible exportar el reporte."
                                exportando = false
                            }
                        }
                    }
                ) {
                    Text(
                        if (exportando) "Exportando..."
                        else "Exportar CSV"
                    )
                }

                if (mensaje.isNotBlank()) {
                    Text(mensaje)
                }

                if (reporte.filas.isEmpty()) {
                    Text("No hay movimientos para este periodo.")
                }

                reporte.filas.take(100).forEach { movimiento ->
                    TarjetaMovimientoPersonal(
                        movimiento = movimiento,
                        estancias = nombresEstancias
                    )
                }

                if (reporte.total > 100) {
                    Text(
                        "Se muestran los primeros 100 registros"
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaMovimientoPersonal(
    movimiento: MovimientoPersonalApi,
    estancias: Map<Int, String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(
                alpha = 0.08f
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                nombreCatalogo(movimiento.tipo),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text("Usuario: #${movimiento.usuarioId}")

            Text(
                formatearFechaHora(movimiento.ocurridoEn),
                fontSize = 14.sp
            )

            movimiento.origenId?.let { id ->
                Text("Origen: ${estancias[id] ?: "#$id"}")
            }

            movimiento.destinoId?.let { id ->
                Text("Destino: ${estancias[id] ?: "#$id"}")
            }

            movimiento.actorUsuarioId?.let { id ->
                Text("Registrado por: #$id")
            }

            movimiento.causa?.let {
                Text("Causa: $it")
            }
        }
    }
}