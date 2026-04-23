package com.ucb.app.config.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FormDraftDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: FormDraftEntity)

    @Query("SELECT * FROM form_drafts WHERE formId = :id")
    suspend fun getDraft(id: String): FormDraftEntity?

    @Query("SELECT * FROM form_drafts WHERE synced = 0")
    suspend fun getPendingDrafts(): List<FormDraftEntity>

    @Query("UPDATE form_drafts SET synced = 1 WHERE formId = :id")
    suspend fun markAsSynced(id: String)
}