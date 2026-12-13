package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LocalProfileEntity::class,
        LocalYearResultEntity::class,
        LocalCourseResultEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NuCgpaDatabase : RoomDatabase() {
    abstract fun nuCgpaDao(): NuCgpaDao

    companion object {
        @Volatile
        private var INSTANCE: NuCgpaDatabase? = null

        fun getInstance(context: Context): NuCgpaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NuCgpaDatabase::class.java,
                    "nu_cgpa_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
