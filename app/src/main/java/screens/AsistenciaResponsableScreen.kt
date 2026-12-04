package com.example.staffnest.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.model.CodigoVigente
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberDatosEstancia
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import kotlin.time.Duration.Companion.seconds

@Composable
fun AsistenciaResponsable(
    regresar: () -> Unit,
    puedeVerCodigo: Boolean = true,
    puedeRegistrarGrupo: Boolean = true
) {
    val estanciaId = SesionActual.usuario?.estancia_id ?: return
    val datos = rememberDatosEstancia(false)
    val scope = rememberCoroutineScope()

    var codigo by remember { mutableStateOf<CodigoVigente?>(null) }
    var tiempo by remember { mutableStateOf(0L) }
    var cargando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    LaunchedEffect(codigo) {
        val actual = codigo

        if (actual != null) {
            val vencimiento = runCatching {
                Instant.parse(actual.validoHasta)
            }.getOrNull()

            if (vencimiento == null) {
                codigo = null
            } else {
                while (true) {
                    tiempo = Duration.between(
                        Instant.now(), vencimiento
                    ).seconds.coerceAtLeast(0)

                    if (tiempo <= 0) {
                        codigo = null
                        break
                    }

                    delay(1.seconds)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        TextButton(onClick = regresar) {
            Text("Regresar")
        }

        Text(
            "Registrar asistencia",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            datos.estancia?.nombre ?: "Mi estancia",
            fontSize = 17.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (puedeVerCodigo) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(
                        alpha = 0.10f
                    )
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Código de asistencia",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        codigo?.codigo ?: "Sin código activo",
                        fontSize = if (codigo == null) 18.sp else 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (codigo != null) {
                        Text("Expira en $tiempo segundos")
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    Button(
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            cargando = true
                            mensaje = ""

                            scope.launch {
                                try {
                                    val resultado = peticion { token ->
                                        RetrofitClient.api.obtenerCodigoAsistencia(
                                            token, estanciaId
                                        )
                                    }

                                    if (resultado.exito && resultado.datos != null) {
                                        codigo = resultado.datos
                                    } else {
                                        codigo = null
                                        mensaje = resultado.mensaje
                                    }
                                } finally {
                                    cargando = false
                                }
                            }
                        }
                    ) {
                        Text(
                            if (cargando) "Consultando..."
                            else "Consultar código"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "El código es válido para registrar entrada y salida. " +
                        "Se actualiza cada tres minutos."
            )

            if (mensaje.isNotBlank()) {
                Text(mensaje, color = MaterialTheme.colorScheme.error)
            }
        }

        if (puedeRegistrarGrupo) {
            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(20.dp))

            AsistenciaGrupal()
        }

    }
}