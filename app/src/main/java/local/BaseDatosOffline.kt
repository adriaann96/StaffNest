package com.example.staffnest.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 2,
    exportSchema = false
)
abstract class BaseDatosOffline : RoomDatabase() {

    abstract fun datosDao(): DatosLocalesDao

    companion object {

        private val instancias = mutableMapOf<Int, BaseDatosOffline>()

        private val migracion1a2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE marca_provisional ADD COLUMN latitud REAL"
                )
                db.execSQL(
                    "ALTER TABLE marca_provisional ADD COLUMN longitud REAL"
                )

                val tablas = listOf(
                    "estancia",
                    "sala",
                    "usuario",
                    "asistencia",
                    "bitacora"
                )

                for (tabla in tablas) {
                    db.execSQL(
                        "ALTER TABLE $tabla ADD COLUMN visible " +
                                "INTEGER NOT NULL DEFAULT 1"
                    )
                }
            }
        }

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
                    .addMigrations(migracion1a2)
                    .build()
            }
        }

        @Synchronized
        fun cerrar(usuarioId: Int) {
            instancias.remove(usuarioId)?.close()
        }
    }
}