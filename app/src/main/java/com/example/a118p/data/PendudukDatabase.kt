package com.example.a118p.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Penduduk::class], version = 1, exportSchema = false)
abstract class PendudukDatabase : RoomDatabase() {
    abstract fun pendudukDao(): PendudukDao

    companion object {
        @Volatile private var INSTANCE: PendudukDatabase? = null

        fun getDatabase(context: Context): PendudukDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PendudukDatabase::class.java,
                    "penduduk_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
