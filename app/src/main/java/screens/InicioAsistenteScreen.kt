
package com.example.staffnest.screens

import android.R.attr.fontWeight
import androidx.compose.foundation.background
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
import com.example.staffnest.model.Permiso
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.rememberDatosEstancia
import com.example.staffnest.network.rememberDatosPersonal

@Composable
fun InicioAsistente(
    permisos: List<Permiso>,
    verSalas: Boolean,
    gestionarPersonal: Boolean,
    gestionarHorarios: Boolean,
    gestionarIncidencias: Boolean,
    puedeRegistrarAsistencia: Boolean,
    registrarAsistencia: () -> Unit,
    verSala: (Int) -> Unit
) {

    val datos = rememberDatosEstancia(verSalas)
    val datosPersonal = rememberDatosPersonal(gestionarPersonal)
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
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(
            modifier = Modifier.height(5.dp)
        )

        Text(
            text = datos.estancia?.nombre ?: "Mi estancia",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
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
            modifier = Modifier.height(5.dp)
        )

        Text(
            text = SesionActual.usuario?.let {
                "${it.nombre} ${it.apellido} - Asistente"
            } ?: "Perfil de asistente",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(
            modifier = Modifier.height(25.dp)
        )

        if (
            gestionarPersonal ||
            puedeRegistrarAsistencia ||
            gestionarIncidencias ||
            verSalas
        ) {

            Text(
                text = "Resumen de mi estancia",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            if (
                gestionarPersonal ||
                puedeRegistrarAsistencia
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    if (gestionarPersonal) {
                        tarjetaresumenresponsable(
                            numero = programados?.toString() ?: "-",
                            texto = "Programados\nahora",
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 6.dp)
                        )
                    }

                    if (puedeRegistrarAsistencia) {
                        tarjetaresumenresponsable(
                            numero = presentes?.toString() ?: "-",
                            texto = "Presentes\nahora",
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 6.dp)
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )
            }

            if (gestionarIncidencias || verSalas) {

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    if (gestionarIncidencias) {
                        tarjetaresumenresponsable(
                            numero = "-",
                            texto = "Incidencias\nhoy",
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 6.dp)
                        )
                    }

                    if (verSalas) {
                        tarjetaresumenresponsable(
                            numero = "-",
                            texto = "Salas con\nalerta",
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 6.dp)
                        )
                    }
                }
            }
        }

        if (puedeRegistrarAsistencia) {

            Spacer(
                modifier = Modifier.height(25.dp)
            )

            Button(
                onClick = {
                    registrarAsistencia()
                },

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(18.dp)
            ) {

                Text(
                    text = "Registrar asistencia",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (verSalas) {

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
        }

        Spacer(
            modifier = Modifier.height(25.dp)
        )

        Text(
            text = "Mis permisos",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(
            modifier = Modifier.height(15.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(20.dp),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primary.copy(
                        alpha = 0.10f
                    )
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                if (permisos.isEmpty()) {
                    Text("No tienes permisos asignados.")
                } else {
                    permisos.forEach { permiso ->
                        PermisosAsistente(
                            texto = permiso.descripcion,
                            autorizado = true
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text(
                    text = "Los permisos son asignados por la responsable de la estancia.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Spacer(
            modifier = Modifier.height(100.dp)
        )
    }
}

@Composable
fun PermisosAsistente(
    texto: String,
    autorizado: Boolean
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        Text(
            text = texto,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = if (autorizado) {
                "Autorizado"
            } else {
                "Restringido"
            },

            fontSize = 13.sp,

            fontWeight = FontWeight.Bold,

            color = if (autorizado) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.error
            }
        )
    }
}
