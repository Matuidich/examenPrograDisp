package com.ucb.app.config.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AppEventEntity::class, FormDraftEntity::class], // Añadido FormDraftEntity
    version = 2, // Sube la versión a 2
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appEventDao(): AppEventDao
    abstract fun formDraftDao(): FormDraftDao // Añadido este DAO
}