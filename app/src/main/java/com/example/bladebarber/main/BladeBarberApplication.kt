package com.example.bladebarber.main

import android.app.Application
import com.example.bladebarber.core.di.AppContainer
import com.example.bladebarber.core.notifications.BladeBarberMessagingService

class BladeBarberApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        BladeBarberMessagingService.createNotificationChannel(this)
    }
}
