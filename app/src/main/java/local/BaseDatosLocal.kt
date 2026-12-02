package com.example.staffnest.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert

@Entity(tableName = "horarios_locales")
data class HorarioLocal(
    @PrimaryKey val usuarioId: Int,
    val contenido: ByteArray,
    val iv: ByteArray
)

@Dao
interface HorarioDao {

    @Upsert
    suspend fun guardar(horario: HorarioLocal)

    @Query("SELECT * FROM horarios_locales WHERE usuarioId = :usuarioId")
    suspend fun consultar(usuarioId: Int): HorarioLocal?
}

@Database(
    entities = [HorarioLocal::class],
    version = 1,
    exportSchema = false
)
abstract class BaseDatosLocal : RoomDatabase() {

    abstract fun horarioDao(): HorarioDao

    companion object {
        @Volatile
        private var instancia: BaseDatosLocal? = null

        fun obtener(contexto: Context): BaseDatosLocal {
            return instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    contexto.applicationContext,
                    BaseDatosLocal::class.java,
                    "staffnest_local"
                ).build().also {
                    instancia = it
                }
            }
        }
    }
}