package com.ucb.app.config.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "form_drafts")
data class FormDraftEntity(
    @PrimaryKey
    val formId: String = "main_form",
    val content: String, // Aquí guardaremos el JSON o texto del formulario
    val lastUpdated: Long,
    val synced: Boolean = false
)