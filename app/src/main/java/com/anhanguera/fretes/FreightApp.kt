package com.anhanguera.fretes

import android.app.Application
import com.anhanguera.fretes.data.AppDatabase
import com.anhanguera.fretes.data.FreightRepository
import com.anhanguera.fretes.monitor.StartupMonitor

class FreightApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: FreightRepository by lazy { FreightRepository(database.freightDao()) }

    override fun onCreate() {
        super.onCreate()
        StartupMonitor.init(this)
    }
}