package com.auraisland.app

import android.app.Application

class AuraIslandApp : Application() {
    lateinit var container: AuraContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AuraContainer(this)
    }
}
