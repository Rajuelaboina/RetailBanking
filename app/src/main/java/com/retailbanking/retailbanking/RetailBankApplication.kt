package com.retailbanking.retailbanking

import android.app.Application
import com.retailbanking.retailbanking.di.AppContainer

class RetailBankApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
