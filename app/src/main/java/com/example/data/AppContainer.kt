package com.example.data

import android.content.Context

class AppContainer(private val context: Context) {
    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    val scanRepository: ScanRepository by lazy {
        ScanRepository(database.scanHistoryDao())
    }

    val myQrRepository: MyQrRepository by lazy {
        MyQrRepository(database.myQrDao())
    }

    val settingsManager: SettingsManager by lazy {
        SettingsManager(context)
    }
}
