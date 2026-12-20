package com.jaxx.onlinetracker

import android.app.Application
import com.jaxx.onlinetracker.data.local.JaxxDatabase
import com.jaxx.onlinetracker.data.repository.TrackerRepository
import com.jaxx.onlinetracker.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class JaxxApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: JaxxDatabase by lazy {
        JaxxDatabase.getInstance(this)
    }

    val repository: TrackerRepository by lazy {
        TrackerRepository(database)
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
        appScope.launch {
            repository.ensureDefaultPreferences()
        }
    }
}
