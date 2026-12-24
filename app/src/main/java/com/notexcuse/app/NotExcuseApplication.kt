package com.notexcuse.app

import android.app.Application
import androidx.work.Configuration
import com.notexcuse.app.di.AppContainer
import com.notexcuse.app.worker.NotExcuseWorkerFactory
import com.notexcuse.app.worker.WorkScheduler

class NotExcuseApplication : Application(), Configuration.Provider {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.notificationHelper.createChannels()
        WorkScheduler.scheduleAll(this)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(
                NotExcuseWorkerFactory(
                    repository = container.repository,
                    notificationHelper = container.notificationHelper,
                    timeProvider = container.timeProvider
                )
            )
            .build()
}
