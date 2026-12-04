package com.example.staffnest.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object ClaveBaseLocal {

    @Synchronized
    fun obtener(contexto: Context, usuarioId: Int): ByteArray {
        val alias = "staffnest_offline_$usuarioId"
        val preferencias = contexto.getSharedPreferences(
            "claves_bases_locales",
            Context.MODE_PRIVATE
        )

        val almacen = KeyStore.getInstance("AndroidKeyStore")
        almacen.load(null)

        val contenido = preferencias.getString(alias, null)

        if (contenido != null) {
            val clave = almacen.getKey(alias, null) as? SecretKey
                ?: error("No se encontró la clave de cifrado.")

            val datos = Base64.decode(contenido, Base64.NO_WRAP)
            val iv = datos.copyOfRange(0, 12)
            val cifrado = Cipher.getInstance("AES/GCM/NoPadding")

            cifrado.init(
                Cipher.DECRYPT_MODE,
                clave,
                GCMParameterSpec(128, iv)
            )

            cifrado.updateAAD(alias.toByteArray())

            return cifrado.doFinal(
                datos.copyOfRange(12, datos.size)
            )
        }

        check(!contexto.getDatabasePath("$alias.db").exists()) {
            "No se encontró la clave de la base existente."
        }

        val clave = almacen.getKey(alias, null) as? SecretKey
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

        val password = ByteArray(32)
        SecureRandom().nextBytes(password)

        val cifrado = Cipher.getInstance("AES/GCM/NoPadding")
        cifrado.init(Cipher.ENCRYPT_MODE, clave)
        cifrado.updateAAD(alias.toByteArray())

        val datos = cifrado.iv + cifrado.doFinal(password)

        val guardado = preferencias.edit()
            .putString(
                alias,
                Base64.encodeToString(datos, Base64.NO_WRAP)
            )
            .commit()

        check(guardado) {
            "No fue posible guardar la clave cifrada."
        }

        return password
    }
}