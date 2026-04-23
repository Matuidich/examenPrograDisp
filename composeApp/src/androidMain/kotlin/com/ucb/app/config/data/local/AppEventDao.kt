package com.ucb.app.config.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface AppEventDao {

    @Insert
    suspend fun insertEvent(event: AppEventEntity)

    @Query("SELECT * FROM app_events WHERE synced = 0")
    suspend fun getPendingEvents(): List<AppEventEntity>

    @Query("UPDATE app_events SET synced = 1 WHERE id = :eventId")
    suspend fun markAsSynced(eventId: Int)
}