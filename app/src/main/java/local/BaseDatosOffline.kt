package com.example.staffnest.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(
    entities = [
        EstanciaLocal::class,
        SalaLocal::class,
        UsuarioLocal::class,
        ContextoLocal::class,
        PermisoLocal::class,
        AsistenciaLocal::class,
        MarcaProvisional::class,
        BitacoraLocal::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BaseDatosOffline : RoomDatabase() {

    abstract fun datosDao(): DatosLocalesDao

    companion object {

        private val instancias = mutableMapOf<Int, BaseDatosOffline>()

        @Synchronized
        fun obtener(
            contexto: Context,
            usuarioId: Int
        ): BaseDatosOffline {
            require(usuarioId > 0)

            return instancias.getOrPut(usuarioId) {
                val app = contexto.applicationContext

                System.loadLibrary("sqlcipher")

                val clave = ClaveBaseLocal.obtener(app, usuarioId)

                Room.databaseBuilder(
                    app,
                    BaseDatosOffline::class.java,
                    "staffnest_offline_$usuarioId.db"
                )
                    .openHelperFactory(
                        SupportOpenHelperFactory(clave)
                    )
                    .build()
            }
        }

        @Synchronized
        fun cerrar(usuarioId: Int) {
            instancias.remove(usuarioId)?.close()
        }
    }
}