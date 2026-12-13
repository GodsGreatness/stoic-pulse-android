package com.stoicpulse.app

import android.app.Application
import com.stoicpulse.app.di.AppContainer
import com.stoicpulse.app.worker.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class StoicPulseApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannel(this)

        // Ensure Room database is opened and seeded cleanly on cold launch
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            com.stoicpulse.app.data.local.AppDatabase.seedInitialData(container.database)
        }
    }
}
