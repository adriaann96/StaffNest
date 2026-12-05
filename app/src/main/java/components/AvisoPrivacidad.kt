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
                    "La Fundación Estancias Infantiles Sonrisas de Cristal A.C. " +
                            "es responsable del tratamiento de los datos personales " +
                            "utilizados mediante StaffNest."
                )

                Text("Datos recopilados", fontWeight = FontWeight.Bold)

                Text(
                    "Nombre, apellido, correo institucional, rol, tipo de personal, " +
                            "estancia, sala, horarios, asistencias, retardos, ausencias, " +
                            "solicitudes e incidencias."
                )

                Text("Finalidad de los datos", fontWeight = FontWeight.Bold)

                Text(
                    "Identificar a los usuarios, administrar al personal, controlar " +
                            "el acceso al sistema, registrar asistencias, gestionar " +
                            "solicitudes e incidencias y generar estadísticas y reportes."
                )

                Text("Almacenamiento de la información", fontWeight = FontWeight.Bold)

                Text(
                    "La información se almacena en una base de datos PostgreSQL " +
                            "en servidores del Tecnológico de Monterrey. La comunicación " +
                            "utiliza HTTPS y las contraseñas se protegen mediante Argon2id. " +
                            "La información almacenada localmente para el funcionamiento " +
                            "sin conexión se protege mediante cifrado."
                )

                Text("Ubicación", fontWeight = FontWeight.Bold)

                Text(
                    "La ubicación del dispositivo se consulta al registrar entradas " +
                            "y salidas para verificar la cercanía a la estancia. " +
                            "Durante el funcionamiento sin conexión, las coordenadas " +
                            "se conservan en el almacenamiento local cifrado para " +
                            "permitir la validación y sincronización de los registros."
                )

                Text("Acceso y compartición de datos", fontWeight = FontWeight.Bold)

                Text(
                    "El acceso se restringe según el perfil, los permisos y la " +
                            "estancia asignada. Los datos no se compartirán con terceros " +
                            "para finalidades distintas a las establecidas, salvo por " +
                            "obligación legal o necesidades de operación del servicio."
                )

                Text("Conservación de los datos", fontWeight = FontWeight.Bold)

                Text(
                    "Los datos se conservarán durante el tiempo necesario para " +
                            "cumplir las funciones administrativas y operativas, " +
                            "atender obligaciones legales y resolver aclaraciones, " +
                            "conforme a la política de conservación de la Fundación."
                )

                Text("Derechos ARCO", fontWeight = FontWeight.Bold)

                Text(
                    "Para ejercer los derechos de acceso, rectificación, cancelación " +
                            "u oposición, comuníquese mediante el correo institucional " +
                            "de Presidencia de la Fundación. La solicitud deberá incluir " +
                            "su nombre, los datos involucrados, el derecho que desea " +
                            "ejercer y un medio para recibir respuesta."
                )

                Text(
                    "Este aviso se fundamenta en la Ley Federal de Protección de " +
                            "Datos Personales en Posesión de los Particulares."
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