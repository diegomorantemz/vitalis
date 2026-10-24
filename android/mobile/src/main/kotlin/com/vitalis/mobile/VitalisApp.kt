package com.vitalis.mobile

import android.app.Application
import com.vitalis.mobile.data.AppContainer

class VitalisApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
