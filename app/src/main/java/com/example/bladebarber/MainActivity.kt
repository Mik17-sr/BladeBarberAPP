package com.example.bladebarber

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.bladebarber.core.locale.AppLanguage
import com.example.bladebarber.main.BladeBarberApp
import com.example.bladebarber.main.BladeBarberApplication

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrapBaseContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val container = (application as BladeBarberApplication).container
            BladeBarberApp(container)
        }
    }
}
