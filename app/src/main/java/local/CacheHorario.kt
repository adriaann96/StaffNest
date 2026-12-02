package com.example.staffnest.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.example.staffnest.model.AsistenciaApi
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.collections.filter

object CacheHorario {

    private const val ALIAS = "staffnest_horario"

    @Synchronized
    private fun obtenerClave(): SecretKey {
        val almacen = KeyStore.getInstance("AndroidKeyStore")
        almacen.load(null)

        val existente = almacen.getKey(ALIAS, null) as? SecretKey

        if (existente != null) return existente

        val generador = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        generador.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or
                        KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .setKeySize(256)
                .build()
        )

        return generador.generateKey()
    }

    suspend fun guardar(
        contexto: Context,
        usuarioId: Int,
        asistencias: List<AsistenciaApi>
    ) = withContext(Dispatchers.IO) {
        val horarios = asistencias.filter {
            it.usuarioId == usuarioId
        }.map {
            it.copy(
                entrada = null,
                salida = null,
                estatusEntrada = null
            )
        }

        val contenido = Gson().toJson(horarios)
            .toByteArray(Charsets.UTF_8)

        val cifrado = Cipher.getInstance("AES/GCM/NoPadding")
        cifrado.init(Cipher.ENCRYPT_MODE, obtenerClave())
        cifrado.updateAAD(usuarioId.toString().toByteArray())

        val registro = HorarioLocal(
            usuarioId = usuarioId,
            contenido = cifrado.doFinal(contenido),
            iv = cifrado.iv
        )

        BaseDatosLocal.obtener(contexto)
            .horarioDao()
            .guardar(registro)
    }

    suspend fun consultar(
        contexto: Context,
        usuarioId: Int
    ): List<AsistenciaApi>? = withContext(Dispatchers.IO) {
        val registro = BaseDatosLocal.obtener(contexto)
            .horarioDao()
            .consultar(usuarioId)
            ?: return@withContext null

        val cifrado = Cipher.getInstance("AES/GCM/NoPadding")

        cifrado.init(
            Cipher.DECRYPT_MODE,
            obtenerClave(),
            GCMParameterSpec(128, registro.iv)
        )

        cifrado.updateAAD(usuarioId.toString().toByteArray())

        val contenido = cifrado.doFinal(registro.contenido)
            .toString(Charsets.UTF_8)

        Gson().fromJson(
            contenido,
            Array<AsistenciaApi>::class.java
        ).toList()
    }
}