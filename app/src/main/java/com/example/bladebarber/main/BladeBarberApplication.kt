package com.example.bladebarber.main

import android.app.Application
import com.example.bladebarber.core.di.AppContainer

class BladeBarberApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
