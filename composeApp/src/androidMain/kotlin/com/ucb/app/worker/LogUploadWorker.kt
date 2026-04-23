package com.ucb.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.database.FirebaseDatabase
import com.ucb.app.config.data.local.DatabaseProvider
import kotlinx.coroutines.tasks.await

class LogUploadWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val db = DatabaseProvider.getDatabase(applicationContext)
        val eventDao = db.appEventDao()
        val formDao = db.formDraftDao()

        return try {
            // 1. Sincronizar Eventos (Punto 4)
            val pendingEvents = eventDao.getPendingEvents()
            val eventsRef = FirebaseDatabase.getInstance().getReference("app_events")

            pendingEvents.forEach { event ->
                val eventMap = mapOf(
                    "type" to event.type,
                    "timestamp" to event.timestamp
                )
                eventsRef.push().setValue(eventMap).await()
                eventDao.markAsSynced(event.id)
            }

            // 2. Sincronizar Formularios (Punto 6)
            val pendingForms = formDao.getPendingDrafts()
            val formsRef = FirebaseDatabase.getInstance().getReference("form_drafts")

            pendingForms.forEach { draft ->
                val draftMap = mapOf(
                    "content" to draft.content,
                    "lastUpdated" to draft.lastUpdated
                )
                formsRef.child(draft.formId).setValue(draftMap).await()
                formDao.markAsSynced(draft.formId)
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}