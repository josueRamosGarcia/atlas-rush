package com.atlasrush.app

import android.app.Application
import com.atlasrush.app.core.di.AppContainer

class AtlasRushApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
