package com.ucb.app

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.*
import com.ucb.app.config.RemoteConfigManager
import com.ucb.app.config.data.local.AppEventEntity
import com.ucb.app.config.data.local.DatabaseProvider
import com.ucb.app.worker.LogUploadWorker
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import com.ucb.app.di.getModules
import com.ucb.app.di.platformModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import java.util.concurrent.TimeUnit

class AndroidApp : Application(), DefaultLifecycleObserver {

    override fun onCreate() {
        super<Application>.onCreate()

        // Inicializar Koin
        startKoin {
            androidLogger()
            androidContext(this@AndroidApp)
            modules(getModules() + platformModule)
        }

        // Registra el observador de ciclo de vida global
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)

        // PUNTO 8: Configuración remota del intervalo de sincronización
        RemoteConfigManager.fetchConfig { interval ->
            val syncRequest = PeriodicWorkRequestBuilder<LogUploadWorker>(interval, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build())
                .build()

            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "LogSync",
                ExistingPeriodicWorkPolicy.REPLACE,
                syncRequest
            )
        }
    }

    override fun onStart(owner: LifecycleOwner) {
        // PUNTO 4: Registro de apertura
        logAppEvent("OPEN")
    }

    override fun onStop(owner: LifecycleOwner) {
        // PUNTO 4: Registro de cierre
        logAppEvent("CLOSE")
    }

    private fun logAppEvent(type: String) {
        MainScope().launch {
            try {
                val db = DatabaseProvider.getDatabase(this@AndroidApp)
                db.appEventDao().insertEvent(
                    AppEventEntity(
                        type = type,
                        timestamp = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}