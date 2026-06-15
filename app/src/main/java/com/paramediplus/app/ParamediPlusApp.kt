package com.paramediplus.app

import android.app.Application
import com.paramediplus.app.data.local.SessionStore
import com.paramediplus.app.data.network.ApiClient

class ParamediPlusApp : Application() {
    lateinit var sessionStore: SessionStore
        private set

    override fun onCreate() {
        super.onCreate()
        sessionStore = SessionStore(this)
        ApiClient.init(sessionStore)
    }
}
