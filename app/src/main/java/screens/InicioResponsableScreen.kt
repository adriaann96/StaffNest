package com.example.staffnest.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.staffnest.network.rememberDatosEstancia
import com.example.staffnest.network.rememberDatosPersonal

@Composable
fun InicioResponsable(
    registrarAsistencia: () -> Unit,
    verSala: (Int) -> Unit,
    //verSolicitudes: () -> Unit
) {

    val datos = rememberDatosEstancia(verSalas = true)

    val datosPersonal = rememberDatosPersonal(true)
    val personal = datosPersonal.personal

    val presentes = personal?.count {
        it.disponibilidad == "en_turno"
    }

    val programados = personal?.count {
        it.turno != null
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
            .verticalScroll(
                rememberScrollState()
            )
            .padding(20.dp)
    ) {

        Text(
            text = "Mi estancia",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color =
                MaterialTheme.colorScheme.onBackground
        )


        Spacer(
            modifier = Modifier.height(5.dp)
        )


        Text(
            text = datos.estancia?.nombre ?: "Mi estancia",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color =
                MaterialTheme.colorScheme.primary
        )

        if (datos.cargando) {
            Text("Consultando información...")
        }

        if (datos.mensaje.isNotBlank()) {
            Text(datos.mensaje, color = MaterialTheme.colorScheme.error)
            Button(onClick = datos.reintentar) {
                Text("Reintentar")
            }
        }

        if (datosPersonal.mensaje.isNotBlank()) {
            Text(datosPersonal.mensaje)

            TextButton(onClick = datosPersonal.reintentar) {
                Text("Reintentar consulta de personal")
            }
        }

        Spacer(
            modifier = Modifier.height(25.dp)
        )


        Text(
            text = "Resumen de mi estancia",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color =
                MaterialTheme.colorScheme.onBackground
        )


        Spacer(
            modifier = Modifier.height(15.dp)
        )


        Row(
            modifier = Modifier.fillMaxWidth()
        ) {

            tarjetaresumenresponsable(
                numero = programados?.toString() ?: "-",
                texto = "Programados\nahora",
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp)
            )


            tarjetaresumenresponsable(
                numero = presentes?.toString() ?: "-",
                texto = "Presentes\nahora",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 6.dp)
            )
        }


        Spacer(
            modifier = Modifier.height(12.dp)
        )


        Row(
            modifier = Modifier.fillMaxWidth()
        ) {

            tarjetaresumenresponsable(
                numero =
                    "-",
                texto =
                    "Incidencias\nhoy",
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp)
            )

            val salas = datos.salas

            val salasConAlerta = if (salas != null && personal != null) {
                if (salas.all { it.min_personal_requerido != null }) {
                    salas.count { sala ->
                        val actual = personal.count {
                            it.sala_id == sala.id && it.disponibilidad == "en_turno"
                        }

                        actual < (sala.min_personal_requerido ?: 0)
                    }
                } else null
            } else null

            tarjetaresumenresponsable(
                numero = salasConAlerta?.toString() ?: "-",
                texto = "Salas con\nalerta",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 6.dp)
            )
        }


        // Registrar asistencia se queda porque
        // no existe como opción en la barra inferior.

        Spacer(
            modifier = Modifier.height(25.dp)
        )


        Button(
            onClick = {
                registrarAsistencia()
            },

            modifier =
                Modifier.fillMaxWidth(),

            shape =
                RoundedCornerShape(18.dp)
        ) {

            Text(
                text = "Registrar asistencia",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }


        Spacer(
            modifier = Modifier.height(30.dp)
        )


        Text(
            text = "Estado de salas",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )


        Spacer(
            modifier = Modifier.height(15.dp)
        )


        ListaSalas(
            salas = datos.salas,
            personal = personal,
            verSala = verSala
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )


        Spacer(
            modifier = Modifier.height(100.dp)
        )
    }
}


@Composable
fun tarjetaresumenresponsable(
    numero: String,
    texto: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primary.copy(
                        alpha = 0.10f
                    )
            )
    ) {

        Column(
            modifier =
                Modifier.padding(18.dp)
        ) {

            Text(
                text = numero,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color =
                    MaterialTheme.colorScheme.primary
            )


            Spacer(
                modifier = Modifier.height(5.dp)
            )


            Text(
                text = texto,
                fontSize = 14.sp,
                color =
                    MaterialTheme.colorScheme.onBackground
            )
        }
    }
}


@Composable
fun tarjetasalaresponsable(
    nombre: String,
    actual: Int,
    requerido: Int,
    accion: () -> Unit
) {

    val completa =
        actual >= requerido


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                accion()
            },

        shape =
            RoundedCornerShape(18.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primary.copy(
                        alpha = 0.08f
                    )
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text = nombre,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color =
                        MaterialTheme.colorScheme.onBackground
                )


                Spacer(
                    modifier = Modifier.height(4.dp)
                )


                Text(
                    text =
                        "$actual/$requerido personal",

                    fontSize = 14.sp,

                    color =
                        MaterialTheme.colorScheme.onBackground
                )


                Spacer(
                    modifier = Modifier.height(3.dp)
                )


                Text(
                    text =
                        if (completa) {
                            "Personal completo"
                        } else {
                            "Personal insuficiente"
                        },

                    fontSize = 13.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        if (completa) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                )
            }


            Text(
                text = "›",
                fontSize = 28.sp,
                color =
                    MaterialTheme.colorScheme.onBackground
            )
        }
    }
}


@Composable
fun tarjetasolicitudesresponsable(
    cantidad: Int,
    accion: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                accion()
            },

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primary.copy(
                        alpha = 0.10f
                    )
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text =
                        "Solicitudes de empleados",

                    fontSize = 17.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        MaterialTheme.colorScheme.onBackground
                )


                Spacer(
                    modifier = Modifier.height(5.dp)
                )


                Text(
                    text =
                        "$cantidad pendientes",

                    fontSize = 14.sp,

                    color =
                        MaterialTheme.colorScheme.onBackground
                )


                Spacer(
                    modifier = Modifier.height(3.dp)
                )


                Text(
                    text = "Solo consulta",
                    fontSize = 12.sp,
                    color =
                        MaterialTheme.colorScheme.primary
                )
            }


            Text(
                text = "›",
                fontSize = 28.sp,
                color =
                    MaterialTheme.colorScheme.onBackground
            )
        }
    }
}