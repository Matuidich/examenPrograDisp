package com.ucb.app.config

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

object RemoteConfigManager {
    private val remoteConfig = FirebaseRemoteConfig.getInstance()

    init {
        val configSettings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(3600)
            .build()
        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.setDefaultsAsync(mapOf("sync_interval" to 15L))
    }

    fun fetchConfig(onComplete: (Long) -> Unit) {
        remoteConfig.fetchAndActivate().addOnCompleteListener {
            val interval = remoteConfig.getLong("sync_interval")
            onComplete(if (interval < 15) 15 else interval) // Mínimo 15 min por restricción de Android
        }
    }
}
