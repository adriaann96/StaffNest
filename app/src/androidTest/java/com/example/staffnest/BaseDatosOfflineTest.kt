package com.example.staffnest

import com.example.staffnest.local.BaseDatosOffline
import com.example.staffnest.local.PermisoLocal
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue

@RunWith(AndroidJUnit4::class)
class BaseDatosOfflineTest {

    @Test
    fun almacenamientoCifrado() = runBlocking {
        val contexto = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val usuarioId = Int.MAX_VALUE
        val base = BaseDatosOffline.obtener(
            contexto,
            usuarioId
        )

        try {
            base.datosDao().guardarPermisos(
                listOf(PermisoLocal("prueba.local"))
            )

            val cifrado = base.openHelper
                .writableDatabase
                .query("PRAGMA cipher_version")
                .use {
                    it.moveToFirst() &&
                            it.getString(0).isNotBlank()
                }

            assertTrue(cifrado)

            BaseDatosOffline.cerrar(usuarioId)

            val recuperada = BaseDatosOffline.obtener(
                contexto,
                usuarioId
            )

            assertTrue(
                "prueba.local" in
                        recuperada.datosDao().consultarPermisos()
            )
        } finally {
            BaseDatosOffline.cerrar(usuarioId)
        }
    }
}