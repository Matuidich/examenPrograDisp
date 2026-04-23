package com.ucb.app.warehouse.data

import android.content.Context
import com.ucb.app.config.data.local.DatabaseProvider
import com.ucb.app.config.data.local.FormDraftEntity
import com.ucb.app.warehouse.domain.FormRepository

class AndroidFormRepository(private val context: Context) : FormRepository {
    private val db = DatabaseProvider.getDatabase(context)
    private val dao = db.formDraftDao()

    override suspend fun saveFormDraft(content: String) {
        dao.saveDraft(
            FormDraftEntity(
                content = content,
                lastUpdated = System.currentTimeMillis(),
                synced = false
            )
        )
    }

    override suspend fun getFormDraft(id: String): String? {
        return dao.getDraft(id)?.content
    }
}
