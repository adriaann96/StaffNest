package com.example.staffnest

import android.Manifest
import android.os.SystemClock
import android.os.ParcelFileDescriptor
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class DemostracionTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val args = InstrumentationRegistry.getArguments()
    private val password get() = requireNotNull(args.getString("password")) {
        "Proporciona el argumento de instrumentación password."
    }
    private val espera = args.getString("pausa")?.toLongOrNull() ?: 3500L
    private val hoy get() = LocalDate.now(ZoneId.of("America/Monterrey"))
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    private fun pausa(ms: Long = espera) {
        SystemClock.sleep(ms)
    }

    private fun nodos(matcher: SemanticsMatcher) =
        compose.onAllNodes(matcher).fetchSemanticsNodes()

    private fun esperar(matcher: SemanticsMatcher, timeout: Long = 25000L) {
        compose.waitUntil(timeoutMillis = timeout) { nodos(matcher).isNotEmpty() }
    }

    private fun mostrar(texto: String, parcial: Boolean = false) {
        val matcher = hasText(texto, substring = parcial)
        esperar(matcher)
        val nodo = compose.onAllNodes(matcher).onFirst()
        if (!nodo.isDisplayed()) nodo.performScrollTo()
        nodo.assertIsDisplayed()
        pausa()
    }

    private fun tocar(texto: String, indice: Int = 0) {
        val matcher = hasText(texto) and hasClickAction() and isEnabled()
        compose.waitUntil(timeoutMillis = 25000L) { nodos(matcher).size > indice }
        val nodo = compose.onAllNodes(matcher)[indice]
        if (!nodo.isDisplayed()) nodo.performScrollTo()
        nodo.performClick()
        pausa(500)
    }

    private fun campo(indice: Int, valor: String) {
        val matcher = hasSetTextAction() and isEnabled()
        compose.waitUntil(timeoutMillis = 25000L) { nodos(matcher).size > indice }
        val nodo = compose.onAllNodes(matcher)[indice]
        if (!nodo.isDisplayed()) nodo.performScrollTo()
        nodo.performTextReplacement(valor)
        closeSoftKeyboard()
    }

    private fun entrar(correo: String) {
        esperar(hasText("Iniciar sesión"))
        campo(0, correo)
        campo(1, password)
        val checkbox = compose.onAllNodes(isToggleable()).onFirst()
        if (checkbox.fetchSemanticsNode().config.getOrNull(SemanticsProperties.ToggleableState) == ToggleableState.Off) {
            checkbox.performClick()
        }
        tocar("Iniciar sesión")
        esperar(hasText("Staff Nest") and !hasClickAction())
        // El menú superior confirma que se abandonó la pantalla de login.
        esperar(hasText("☰") and hasClickAction())
        pausa(1500)
    }

    private fun salir() {
        tocar("☰")
        tocar("Cerrar sesión")
        esperar(hasText("Iniciar sesión"))
    }

    private fun responsable() = entrar("responsable.norte@staffnest.test")
    private fun empleado() = entrar("empleado.norte@staffnest.test")
    private fun asistente() = entrar("asistente.norte@staffnest.test")
    private fun presidente() = entrar("presidente@staffnest.test")

    private fun codigo(): String {
        tocar("Registrar asistencia")
        tocar("Consultar código")
        val matcher = SemanticsMatcher("Código de cinco dígitos") { nodo ->
            nodo.config.getOrNull(SemanticsProperties.Text)
                ?.any { it.text.matches(Regex("[0-9]{5}")) } == true
        }
        esperar(matcher)
        val valor = compose.onNode(matcher).fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.Text)!!
            .first { it.text.matches(Regex("[0-9]{5}")) }.text
        pausa()
        return valor
    }

    private fun permisoUbicacion() {
        val pkg = compose.activity.packageName
        val ui = instrumentation.uiAutomation
        ui.grantRuntimePermission(pkg, Manifest.permission.ACCESS_COARSE_LOCATION)
        ui.grantRuntimePermission(pkg, Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private fun marcarEntrada(codigo: String) {
        tocar("Registrar entrada")
        campo(0, codigo)
        tocar("Confirmar código")
        mostrar("Entrada registrada correctamente.")
        mostrar("Registrar salida")
    }

    private fun completarActividad() {
        mostrar("Demo - Revisar lista de materiales")

        val tarea = compose.onAllNodes(isToggleable()).onFirst()

        if (!tarea.isDisplayed()) tarea.performScrollTo()

        val apagada = tarea.fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.ToggleableState) == ToggleableState.Off

        if (apagada) tarea.performClick()

        compose.waitUntil(timeoutMillis = 25000L) {
            val lista = nodos(isToggleable())

            lista.isNotEmpty() &&
                    lista.first().config.getOrNull(SemanticsProperties.ToggleableState) == ToggleableState.On
        }

        pausa()
    }

    private fun solicitarPermiso(motivo: String) {
        tocar("Solicitudes")
        tocar("Nueva solicitud")
        tocar("Tipo de solicitud")
        tocar("Permiso")
        campo(0, hoy.plusDays(7).toString())
        campo(1, hoy.plusDays(7).toString())
        campo(2, motivo)
        tocar("Enviar solicitud")
        mostrar(motivo)
    }

    private fun verResponsable(): String {
        responsable()
        mostrar("Resumen de mi estancia")
        mostrar("Demo - Lactantes")
        tocar("Demo - Lactantes")
        mostrar("Personal asignado:", parcial = true)
        tocar("Regresar")
        tocar("Personal")
        mostrar("Elena Prueba")
        tocar("Horarios")
        pausa()
        pausa()
        tocar("Inicio")
        val valor = codigo()
        salir()
        return valor
    }

    private fun verEmpleado(valor: String?, motivo: String?) {
        empleado()
        if (valor != null) {
            mostrar("Demo - Jornada")
            marcarEntrada(valor)
        } else {
            pausa()
        }
        tocar("Mi horario")
        mostrar("Demo - Jornada")
        mostrar("Demo - Revisar lista de materiales")
        if (valor != null) completarActividad()
        mostrar("Demo - Revisar material de la sala")
        tocar("Estadísticas")
        mostrar("Resumen de asistencias")
        tocar("Ver registro detallado")
        mostrar("Historial de asistencia")
        mostrar("Demo - Jornada")
        tocar("Regresar")
        if (motivo != null) solicitarPermiso(motivo) else {
            tocar("Solicitudes")
            mostrar("Nueva solicitud")
        }
        salir()
    }

    private fun verAsistente() {
        asistente()
        mostrar("Mis permisos")
        mostrar("Autorizado")
        tocar("Personal")
        mostrar("Elena Prueba")
        // El asistente de prueba puede consultar personal, no darlo de alta.
        compose.onNodeWithText("Agregar personal").assertDoesNotExist()
        tocar("Incidencias")
        mostrar("Demo - Material pendiente")
        mostrar("Registrar incidencia")
        salir()
    }

    private fun revisarResponsable(motivo: String?) {
        responsable()
        mostrar("Resumen de mi estancia")
        tocar("Incidencias")
        mostrar("Demo - Material pendiente")
        tocar("Solicitudes")
        if (motivo != null) {
            mostrar(motivo)
            // Solo resolver automáticamente si existe una sola solicitud pendiente.
            val resolver = hasText("Resolver solicitud") and hasClickAction()
            esperar(resolver)
            check(nodos(resolver).size == 1) {
                "Hay varias solicitudes pendientes. Resolver la solicitud demo manualmente."
            }
            tocar("Resolver solicitud")
            campo(0, "Autorizado para la demostración.")
            tocar("Aprobar")
            mostrar("Estado: Aprobada")
        } else {
            pausa()
        }
        tocar("Ausencias")
        mostrar("Ausencias registradas")
        mostrar("Pablo Prueba")
        salir()
    }

    private fun verPresidente() {
        presidente()
        mostrar("Resumen general")
        mostrar("Personal presente en salas:", parcial = true)
        mostrar("Estancia Norte")
        tocar("Estancia Norte")
        mostrar("Demo - Lactantes")
        tocar("Demo - Lactantes")
        mostrar("Personal asignado:", parcial = true)
        tocar("Regresar")
        tocar("Regresar")
        tocar("Estadísticas")
        mostrar("Estadísticas de asistencia")
        mostrar("Turnos concluidos:", parcial = true)
        tocar("Personal")
        mostrar("Distribución actual")
        tocar("Reportes")
        mostrar("Movimientos registrados:", parcial = true)
        mostrar("Exportar CSV")
        salir()
    }

    // Circuito completo: modifica únicamente datos de prueba.
    @Test
    fun demostracion() {
        permisoUbicacion()
        val motivo = "Permiso demo ${System.currentTimeMillis()}"
        val valor = verResponsable()
        verEmpleado(valor, motivo)
        verAsistente()
        revisarResponsable(motivo)
        verPresidente()
    }

    // Alternativa para grabar nuevamente sin repetir marcas ni solicitudes.
    @Test
    fun recorrido() {
        verResponsable()
        verEmpleado(null, null)
        verAsistente()
        revisarResponsable(null)
        verPresidente()
    }

    // Clips independientes si una operación falla durante el circuito.
    @Test fun clipResponsable() { verResponsable() }
    @Test fun clipEmpleado() { verEmpleado(null, null) }
    @Test fun clipAsistente() { verAsistente() }
    @Test fun clipPresidencia() { verPresidente() }

    private fun comandoShell(comando: String) {
        val descriptor = instrumentation.uiAutomation.executeShellCommand(comando)
        ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
    }

    // Ejecutar aparte: solo en emulador; restaura las conexiones al finalizar.
    @Test
    fun horarioOffline() {
        empleado()
        tocar("Mi horario")
        mostrar("Demo - Jornada")
        pausa(2500)
        try {
            comandoShell("svc wifi disable")
            comandoShell("svc data disable")
            pausa(3000)
            tocar("Registro")
            tocar("Mi horario")
            mostrar("Sin conexión. Mostrando horarios guardados.")
            mostrar("Demo - Jornada")
            compose.onNodeWithText("Actividades de hoy").assertDoesNotExist()
        } finally {
            comandoShell("svc wifi enable")
            comandoShell("svc data enable")
        }
        pausa(4000)
        tocar("Actualizar")
        compose.waitUntil(timeoutMillis = 30000L) {
            nodos(hasText("Sin conexión. Mostrando horarios guardados.")).isEmpty() &&
                nodos(hasText("Demo - Jornada")).isNotEmpty()
        }
        mostrar("Demo - Jornada")
        salir()
    }
}
