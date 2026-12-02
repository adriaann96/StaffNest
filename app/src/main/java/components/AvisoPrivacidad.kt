package com.example.staffnest.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AvisoPrivacidad(cerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = cerrar,
        title = {
            Text("Aviso de privacidad")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "StaffNest es una aplicación destinada a la gestión " +
                            "del personal de la Fundación Estancias Sonrisas de Cristal."
                )

                Text("Datos recopilados", fontWeight = FontWeight.Bold)

                Text(
                    "Nombre, correo electrónico, información laboral, " +
                            "horarios, asistencias, solicitudes e incidencias."
                )

                Text("Ubicación", fontWeight = FontWeight.Bold)

                Text(
                    "La ubicación del dispositivo se consulta al registrar " +
                            "la entrada o salida para verificar que el empleado " +
                            "se encuentre cerca de su estancia."
                )

                Text("Finalidad", fontWeight = FontWeight.Bold)

                Text(
                    "Administrar al personal, verificar asistencias y facilitar " +
                            "la operación y supervisión de las estancias."
                )

                Text("Protección de la información", fontWeight = FontWeight.Bold)

                Text(
                    "La comunicación con el servidor utiliza HTTPS. " +
                            "El acceso a la información se limita según el perfil " +
                            "y los permisos de cada usuario."
                )

                Text("Derechos del titular", fontWeight = FontWeight.Bold)

                Text(
                    "Para solicitar acceso, rectificación, cancelación u " +
                            "oposición al tratamiento de sus datos, comuníquese " +
                            "con la administración de la Fundación."
                )
            }
        },
        confirmButton = {
            TextButton(onClick = cerrar) {
                Text("Cerrar")
            }
        }
    )
}