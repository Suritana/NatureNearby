package com.example.naturenearby

import android.app.Application
import com.example.naturenearby.di.AppContainer

class NatureApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
