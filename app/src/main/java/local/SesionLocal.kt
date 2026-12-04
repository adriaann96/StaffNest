package com.example.staffnest.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.staffnest.model.TokenSesion
import com.example.staffnest.model.UsuarioSesion
import com.google.gson.Gson
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object SesionLocal {

    private const val alias = "staffnest_sesion"
    private const val archivo = "sesion_local"

    data class Datos(
        val token: TokenSesion,
        val usuario: UsuarioSesion
    )

    private fun obtenerClave(): SecretKey {
        val almacen = KeyStore.getInstance("AndroidKeyStore")
        almacen.load(null)

        return almacen.getKey(alias, null) as? SecretKey
            ?: KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
            ).apply {
                init(
                    KeyGenParameterSpec.Builder(
                        alias,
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
            }.generateKey()
    }

    @Synchronized
    fun guardar(
        contexto: Context,
        token: TokenSesion,
        usuario: UsuarioSesion
    ) {
        val datos = Gson().toJson(
            Datos(token, usuario)
        ).toByteArray()

        val cifrado = Cipher.getInstance("AES/GCM/NoPadding")

        cifrado.init(
            Cipher.ENCRYPT_MODE,
            obtenerClave()
        )

        val contenido = cifrado.iv + cifrado.doFinal(datos)

        check(
            contexto.getSharedPreferences(
                archivo, Context.MODE_PRIVATE
            ).edit()
                .putString(
                    "contenido",
                    Base64.encodeToString(
                        contenido, Base64.NO_WRAP
                    )
                )
                .commit()
        )
    }

    @Synchronized
    fun consultar(contexto: Context): Datos? {
        return try {
            val contenido = contexto.getSharedPreferences(
                archivo, Context.MODE_PRIVATE
            ).getString("contenido", null) ?: return null

            val datos = Base64.decode(
                contenido, Base64.NO_WRAP
            )

            val cifrado = Cipher.getInstance(
                "AES/GCM/NoPadding"
            )

            cifrado.init(
                Cipher.DECRYPT_MODE,
                obtenerClave(),
                GCMParameterSpec(
                    128, datos.copyOfRange(0, 12)
                )
            )

            val json = cifrado.doFinal(
                datos.copyOfRange(12, datos.size)
            ).decodeToString()

            Gson().fromJson(json, Datos::class.java)

        } catch (_: Exception) {
            limpiar(contexto)
            null
        }
    }

    @Synchronized
    fun limpiar(contexto: Context) {
        val eliminado = contexto.getSharedPreferences(
            archivo, Context.MODE_PRIVATE
        ).edit().clear().commit()

        if (!eliminado) {
            val almacen = KeyStore.getInstance("AndroidKeyStore")
            almacen.load(null)
            almacen.deleteEntry(alias)
        }
    }
}