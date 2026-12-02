package com.example.staffnest.screens

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.example.staffnest.model.OpcionCatalogo
import com.example.staffnest.model.PersonalApi
import com.example.staffnest.model.SalaApi
import com.example.staffnest.model.UsuarioAlta
import com.example.staffnest.model.UsuarioBaja
import com.example.staffnest.model.UsuarioEdicion
import com.example.staffnest.network.RetrofitClient
import com.example.staffnest.network.SesionActual
import com.example.staffnest.network.peticion
import com.example.staffnest.network.rememberDatosEstancia
import com.example.staffnest.network.rememberDatosPersonal
import kotlinx.coroutines.launch


data class PersonalSimulado(
    val id: Int,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val tipoPersonal: String,
    val sala: String,
    val estatus: String
)


@Composable
fun PersonalResponsable(
    permisos: Set<String> = emptySet()
) {
    val usuario = SesionActual.usuario ?: return
    val responsable = usuario.rol == "responsable"
    val verPersonal = responsable || "personal.ver" in permisos
    val crear = responsable || "usuario.crear" in permisos
    val editar = responsable || "usuario.modificar" in permisos
    val verSalas = responsable || "sala.ver" in permisos

    if (!verPersonal) {
        Text("Acceso no autorizado.")
        return
    }

    val datos = rememberDatosPersonal(verPersonal)
    val estancia = rememberDatosEstancia(verSalas)

    var mostrarAlta by rememberSaveable(usuario.id) { mutableStateOf(false) }
    var seleccionadoId by rememberSaveable(usuario.id) { mutableStateOf<Int?>(null) }
    var permisosId by rememberSaveable(usuario.id) { mutableStateOf<Int?>(null) }

    val seleccionado = datos.personal?.firstOrNull {
        it.id == seleccionadoId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Personal",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = estancia.estancia?.nombre ?: "Mi estancia",
            fontSize = 17.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (crear && !mostrarAlta && seleccionadoId == null &&
            permisosId == null
        ) {
            Button(
                onClick = { mostrarAlta = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar personal")
            }
        }

        when {
            mostrarAlta && crear -> {
                FormularioAlta(
                    responsable = responsable,
                    cancelar = { mostrarAlta = false },
                    completar = {
                        mostrarAlta = false
                        datos.reintentar()
                    }
                )
            }

            permisosId != null && responsable -> {
                val id = permisosId

                TextButton(onClick = {
                    permisosId = null
                    datos.reintentar()
                }) {
                    Text("Regresar")
                }

                if (id != null) {
                    key(id) {
                        GestionPermisos(id)
                    }
                }
            }

            datos.cargando -> CircularProgressIndicator()

            datos.mensaje.isNotBlank() -> {
                Text(datos.mensaje)
                Button(onClick = datos.reintentar) {
                    Text("Reintentar")
                }
            }

            seleccionado != null && editar &&
                    seleccionado.rol in listOf("empleado", "asistente") -> {
                FormularioEdicion(
                    empleado = seleccionado,
                    salas = estancia.salas,
                    responsable = responsable,
                    cancelar = { seleccionadoId = null },
                    completar = {
                        seleccionadoId = null
                        datos.reintentar()
                    }
                )
            }

            else -> {
                Button(onClick = datos.reintentar) {
                    Text("Actualizar")
                }

                val personal = datos.personal

                if (personal.isNullOrEmpty()) {
                    Text("No hay personal disponible.")
                } else {
                    personal.forEach { empleado ->
                        TarjetaPersonal(
                            empleado = empleado,
                            puedeEditar = editar &&
                                    empleado.rol in listOf("empleado", "asistente") &&
                                    empleado.estatus !in listOf("baja", "transferido"),
                            gestionarPermisos = responsable &&
                                    empleado.rol == "asistente" &&
                                    empleado.estatus !in listOf("baja", "transferido"),
                            editar = { seleccionadoId = empleado.id },
                            permisos = { permisosId = empleado.id }
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}


@Composable
fun TarjetaPersonal(
    empleado: PersonalApi,
    puedeEditar: Boolean,
    gestionarPermisos: Boolean,
    editar: () -> Unit,
    permisos: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "${empleado.nombre} ${empleado.apellido}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text("Perfil: ${empleado.rol}")
            Text("Estatus: ${empleado.estatus.replace("_", " ")}")
            Text("Disponibilidad: ${empleado.disponibilidad.replace("_", " ")}")

            Text(
                text = empleado.motivo,
                fontSize = 13.sp
            )

            if (puedeEditar) {
                TextButton(onClick = editar) {
                    Text("Editar personal")
                }
            }

            if (gestionarPermisos) {
                TextButton(onClick = permisos) {
                    Text("Gestionar permisos")
                }
            }
        }
    }
}

@Composable
fun FormularioAlta(
    responsable: Boolean,
    cancelar: () -> Unit,
    completar: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var nombre by rememberSaveable { mutableStateOf("") }
    var apellido by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var rol by rememberSaveable { mutableStateOf("empleado") }

    var mensaje by remember { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }
    var passwordInicial by remember { mutableStateOf<String?>(null) }

    Text(
        text = "Agregar personal",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )

    OutlinedTextField(
        value = nombre,
        onValueChange = { nombre = it },
        label = { Text("Nombre") },
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = apellido,
        onValueChange = { apellido = it },
        label = { Text("Apellido") },
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = correo,
        onValueChange = { correo = it },
        label = { Text("Correo") },
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth()
    )

    if (responsable) {
        SelectorPersonal(
            titulo = "Perfil: $rol",
            opciones = listOf("empleado", "asistente"),
            habilitado = !guardando,
            seleccionar = { rol = it }
        )
    }

    if (mensaje.isNotBlank()) {
        Text(mensaje, color = MaterialTheme.colorScheme.error)
    }

    Button(
        enabled = !guardando && passwordInicial == null,
        onClick = {
            if (nombre.isBlank() || apellido.isBlank() ||
                correo.isBlank()
            ) {
                mensaje = "Completa todos los campos"
            } else {
                guardando = true
                mensaje = ""

                scope.launch {
                    try {
                        val resultado = peticion { token ->
                            RetrofitClient.api.crearUsuario(
                                token,
                                UsuarioAlta(
                                    nombre.trim(),
                                    apellido.trim(),
                                    correo.trim(),
                                    if (responsable) rol else "empleado"
                                )
                            )
                        }

                        if (resultado.exito && resultado.datos != null) {
                            passwordInicial = resultado.datos.password_inicial
                        } else {
                            mensaje = resultado.mensaje.ifBlank {
                                "No fue posible registrar el usuario."
                            }
                        }
                    } finally {
                        guardando = false
                    }
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(if (guardando) "Guardando..." else "Guardar")
    }

    TextButton(
        enabled = !guardando,
        onClick = cancelar
    ) {
        Text("Cancelar")
    }

    val password = passwordInicial

    if (password != null) {
        PasswordInicialDialog(
            password = password,
            cerrar = {
                passwordInicial = null
                completar()
            }
        )
    }
}

@Composable
fun PasswordInicialDialog(
    password: String,
    cerrar: () -> Unit
) {
    val actividad = LocalActivity.current

    DisposableEffect(actividad) {
        val ventana = actividad?.window
        val protegido = ventana?.attributes?.flags?.let {
            it and WindowManager.LayoutParams.FLAG_SECURE != 0
        } ?: false

        ventana?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)

        onDispose {
            if (!protegido) {
                ventana?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }

    AlertDialog(
        onDismissRequest = {},
        title = { Text("Usuario registrado") },
        text = {
            Column {
                Text("Contraseña inicial:")
                Text(password, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    "Entrega esta contraseña al usuario de forma segura. No se mostrará nuevamente."
                )
            }
        },
        properties = DialogProperties(
            securePolicy = SecureFlagPolicy.SecureOn
        ),
        confirmButton = {
            TextButton(onClick = cerrar) {
                Text("Entendido")
            }
        }
    )
}

@Composable
fun FormularioEdicion(
    empleado: PersonalApi,
    salas: List<SalaApi>?,
    responsable: Boolean,
    cancelar: () -> Unit,
    completar: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var nombre by rememberSaveable(empleado.id) {
        mutableStateOf(empleado.nombre)
    }
    var apellido by rememberSaveable(empleado.id) {
        mutableStateOf(empleado.apellido)
    }
    var salaId by rememberSaveable(empleado.id) {
        mutableStateOf(empleado.sala_id)
    }
    var tipoId by rememberSaveable(empleado.id) {
        mutableStateOf(empleado.tipo_personal_id)
    }

    var tipos by remember { mutableStateOf<List<OpcionCatalogo>>(emptyList()) }
    var mensaje by remember { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }
    var confirmarBaja by rememberSaveable { mutableStateOf(false) }
    var causa by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val resultado = peticion { token ->
            RetrofitClient.api.obtenerTiposPersonal(token)
        }

        if (resultado.exito && resultado.datos != null) {
            tipos = resultado.datos
        } else {
            mensaje = resultado.mensaje
        }
    }

    Text(
        text = "Editar personal",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )

    OutlinedTextField(
        value = nombre,
        onValueChange = { nombre = it },
        label = { Text("Nombre") },
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = apellido,
        onValueChange = { apellido = it },
        label = { Text("Apellido") },
        enabled = !guardando,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(10.dp))

    SelectorPersonal(
        titulo = "Tipo: ${
            tipos.firstOrNull { it.id == tipoId }?.nombre
                ?: "Sin seleccionar"
        }",
        opciones = tipos.map { it.nombre },
        habilitado = !guardando,
        seleccionar = { nombreTipo ->
            tipoId = tipos.firstOrNull { it.nombre == nombreTipo }?.id
        }
    )

    if (salas != null) {
        SelectorPersonal(
            titulo = "Sala: ${
                salas.firstOrNull { it.id == salaId }?.nombre
                    ?: "Sin seleccionar"
            }",
            opciones = salas.map { it.nombre },
            habilitado = !guardando,
            seleccionar = { nombreSala ->
                salaId = salas.firstOrNull { it.nombre == nombreSala }?.id
            }
        )
    }

    if (mensaje.isNotBlank()) {
        Text(mensaje, color = MaterialTheme.colorScheme.error)
    }

    Button(
        enabled = !guardando,
        onClick = {
            if (nombre.isBlank() || apellido.isBlank()) {
                mensaje = "Completa el nombre y apellido."
            } else {
                guardando = true
                mensaje = ""

                scope.launch {
                    try {
                        val resultado = peticion { token ->
                            RetrofitClient.api.editarUsuario(
                                token,
                                empleado.id,
                                UsuarioEdicion(
                                    nombre = nombre.trim(),
                                    apellido = apellido.trim(),
                                    tipo_personal_id = if (
                                        tipoId != empleado.tipo_personal_id
                                    ) tipoId else null,
                                    sala_id = if (
                                        salaId != empleado.sala_id
                                    ) salaId else null
                                )
                            )
                        }

                        if (resultado.exito) {
                            completar()
                        } else {
                            mensaje = resultado.mensaje
                        }
                    } finally {
                        guardando = false
                    }
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            if (guardando) "Guardando..." else "Guardar"
        )
    }

    if (responsable) {
        TextButton(
            enabled = !guardando,
            onClick = { confirmarBaja = true }
        ) {
            Text(
                text = "Dar de baja",
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    TextButton(
        enabled = !guardando,
        onClick = cancelar
    ) {
        Text("Cancelar")
    }

    if (confirmarBaja && responsable) {
        AlertDialog(
            onDismissRequest = {
                if (!guardando) confirmarBaja = false
            },
            title = { Text("Confirmar baja") },
            text = {
                Column {
                    Text(
                        "Se retirará el acceso del usuario y su programación futura."
                    )

                    OutlinedTextField(
                        value = causa,
                        onValueChange = { causa = it },
                        label = { Text("Motivo de baja") },
                        enabled = !guardando
                    )

                    if (mensaje.isNotBlank()) {
                        Text(mensaje)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !guardando && causa.isNotBlank(),
                    onClick = {
                        guardando = true
                        mensaje = ""

                        scope.launch {
                            try {
                                val resultado = peticion { token ->
                                    RetrofitClient.api.darBajaUsuario(
                                        token,
                                        empleado.id,
                                        UsuarioBaja(causa.trim())
                                    )
                                }

                                if (resultado.exito) {
                                    confirmarBaja = false
                                    completar()
                                } else {
                                    mensaje = resultado.mensaje
                                }
                            } finally {
                                guardando = false
                            }
                        }
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = { confirmarBaja = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun SelectorPersonal(
    titulo: String,
    opciones: List<String>,
    habilitado: Boolean = true,
    seleccionar: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    Column {
        Button(
            enabled = habilitado && opciones.isNotEmpty(),
            onClick = { expandido = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(titulo)
        }

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        seleccionar(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}