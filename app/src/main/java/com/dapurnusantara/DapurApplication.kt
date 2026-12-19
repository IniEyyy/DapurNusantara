package com.dapurnusantara

import android.app.Application
import android.util.Log
import com.dapurnusantara.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DapurApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { container.repository.seedMissing() }
                .onFailure { Log.w("DapurApplication", "Seed import failed", it) }
        }
    }
}
