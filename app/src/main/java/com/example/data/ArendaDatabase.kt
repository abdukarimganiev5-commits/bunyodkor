package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ProductEntity::class, RentalEntity::class, DebtEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ArendaDatabase : RoomDatabase() {
    abstract fun arendaDao(): ArendaDao

    companion object {
        @Volatile
        private var instance: ArendaDatabase? = null

        fun getInstance(context: Context): ArendaDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArendaDatabase::class.java,
                    "arenda_pro.db",
                ).build().also { instance = it }
            }
        }
    }
}
