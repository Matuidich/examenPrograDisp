package com.ucb.app.warehouse.domain

interface FormRepository {
    suspend fun saveFormDraft(content: String)
    suspend fun getFormDraft(id: String = "main_form"): String?
}
