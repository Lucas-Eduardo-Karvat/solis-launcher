package com.lucas.solis

import android.app.Application

class SolisApplication : Application() {
    lateinit var container: SolisAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = SolisAppContainer(this)
    }
}
