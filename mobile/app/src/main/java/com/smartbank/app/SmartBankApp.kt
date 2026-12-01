package com.smartbank.app

import android.app.Application
import com.smartbank.app.di.AppContainer

class SmartBankApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
