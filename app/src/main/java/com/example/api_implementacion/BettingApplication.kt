package com.example.api_implementacion

import android.app.Application
import com.example.api_implementacion.di.AppContainer
import com.example.api_implementacion.di.DefaultAppContainer
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BettingApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
