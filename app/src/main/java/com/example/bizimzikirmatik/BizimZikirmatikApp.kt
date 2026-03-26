package com.example.bizimzikirmatik

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BizimZikirmatikApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        
        val remoteConfig = FirebaseRemoteConfig.getInstance()
        val configSettings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(3600)
            .build()
        remoteConfig.setConfigSettingsAsync(configSettings)
        
        // Varsayılan değerler
        val defaultMap = mapOf(
            "latest_version_code" to 1,
            "update_url" to "https://github.com/Adamhunter108/BizimZikirmatik/releases",
            "is_force_update" to false
        )
        remoteConfig.setDefaultsAsync(defaultMap)
    }
}
